package com.example.promptlab.service;

import com.example.promptlab.entity.*;
import com.example.promptlab.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 三层评估器：
 * 1. JSON 校验：输出能不能被解析？
 * 2. 关键词覆盖率：expected 里的关键词在 actual 里的出现比例
 * 3. LLM-as-judge：用另一个模型当裁判打分
 */
@Service
public class EvalService {

    private static final Logger log = LoggerFactory.getLogger(EvalService.class);

    private final EvalRunRepository runRepo;
    private final EvalResultRepository resultRepo;
    private final PromptRepository promptRepo;
    private final TestSetRepository testSetRepo;
    private final ModelCaller modelCaller;
    private final ObjectMapper objectMapper;

    public EvalService(EvalRunRepository runRepo, EvalResultRepository resultRepo,
                       PromptRepository promptRepo, TestSetRepository testSetRepo,
                       ModelCaller modelCaller, ObjectMapper objectMapper) {
        this.runRepo = runRepo; this.resultRepo = resultRepo;
        this.promptRepo = promptRepo; this.testSetRepo = testSetRepo;
        this.modelCaller = modelCaller; this.objectMapper = objectMapper;
    }

    @Async("taskExecutor")
    public void runAsync(Long evalRunId) {
        EvalRun run = runRepo.findById(evalRunId).orElseThrow();
        run.setStatus("running");
        run.setStartedAt(LocalDateTime.now());
        runRepo.save(run);

        try {
            Prompt prompt = promptRepo.findById(run.getPromptId()).orElseThrow();
            TestSet testSet = testSetRepo.findById(run.getTestSetId()).orElseThrow();

            List<Map<String, String>> testCases = parseTestSet(testSet.getContent());
            List<String> models = parseModels(run.getModel());

            int jsonValidCount = 0;
            double keywordSum = 0;
            double llmJudgeSum = 0;
            int totalResults = 0;

            for (Map<String, String> tc : testCases) {
                String input = tc.get("input");
                String expected = tc.getOrDefault("expected", "");

                for (String model : models) {
                    Map<String, String> vars = new HashMap<>();
                    vars.put("input", input != null ? input : "");

                    String actual = modelCaller.call(model, prompt.getTemplate(), vars);

                    // Layer 1: JSON 校验
                    boolean jsonValid = evaluateJson(actual);
                    if (jsonValid) jsonValidCount++;

                    // Layer 2: 关键词覆盖率
                    double keywordCov = evaluateKeywordCoverage(expected, actual);
                    keywordSum += keywordCov;

                    // Layer 3: LLM-as-judge（deepseek 当裁判，只用真 Key 的模型跑）
                    double llmScore = evaluateByJudge(input, expected, actual);
                    llmJudgeSum += llmScore;

                    // 综合分：JSON 校验 30% + 关键词 30% + LLM judge 40%
                    double score = (jsonValid ? 30 : 0) + (keywordCov * 30) + (llmScore * 4);

                    EvalResult r = EvalResult.builder()
                            .evalRunId(evalRunId)
                            .indexNum(testCases.indexOf(tc))
                            .modelUsed(model)
                            .input(input)
                            .expected(expected)
                            .actual(actual.length() > 500 ? actual.substring(0, 500) + "..." : actual)
                            .jsonValid(jsonValid)
                            .keywordCoverage(keywordCov)
                            .llmJudgeScore(llmScore)
                            .score(score)
                            .createdAt(LocalDateTime.now())
                            .build();
                    resultRepo.save(r);
                    totalResults++;
                }
            }

            int totalCases = testCases.size() * models.size();
            run.setTotal(totalCases);
            run.setScore(totalResults > 0 ? (jsonValidCount + keywordSum * 30 + llmJudgeSum * 4) / totalResults : 0);
            run.setJsonValidRate(totalCases > 0 ? (double) jsonValidCount / totalCases : 0);
            run.setKeywordRate(totalCases > 0 ? keywordSum / totalCases : 0);
            run.setLlmJudgeScore(totalCases > 0 ? llmJudgeSum / totalCases : 0);
            run.setStatus("done");
            run.setFinishedAt(LocalDateTime.now());
            runRepo.save(run);

            log.info("评测 {} 完成：{} 条，综合分 {}", evalRunId, totalResults, run.getScore());

        } catch (Exception e) {
            log.error("评测 {} 失败: {}", evalRunId, e.getMessage(), e);
            run.setStatus("failed");
            run.setErrorMsg(e.getMessage());
            run.setFinishedAt(LocalDateTime.now());
            runRepo.save(run);
        }
    }

    // ========= 三层评估器 =========

    /** Layer 1: JSON 校验 */
    boolean evaluateJson(String output) {
        if (output == null) return false;
        try {
            objectMapper.readTree(output);
            return true;
        } catch (Exception ignored) {}
        // 尝试提取 JSON
        try {
            int start = output.indexOf('{');
            int end = output.lastIndexOf('}');
            if (start >= 0 && end > start) {
                objectMapper.readTree(output.substring(start, end + 1));
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    /** Layer 2: 关键词覆盖率（expected 里的关键词在 actual 里的出现比例） */
    double evaluateKeywordCoverage(String expected, String actual) {
        if (expected == null || expected.isBlank()) return 1.0; // 没有 expected → 默认满分
        if (actual == null || actual.isBlank()) return 0.0;

        // 简单分词：按逗号、顿号、空格、换行、引号分割
        Set<String> keywords = new LinkedHashSet<>();
        for (String w : expected.split("[,，、\\s\\\"'\\[\\]\\{\\}\\n]+")) {
            if (w.length() >= 2) keywords.add(w.toLowerCase());
        }
        if (keywords.isEmpty()) return 1.0;

        String lowerActual = actual.toLowerCase();
        long matched = keywords.stream().filter(kw -> lowerActual.contains(kw)).count();
        return (double) matched / keywords.size();
    }

    /** Layer 3: LLM-as-judge（deepseek 当裁判） */
    double evaluateByJudge(String input, String expected, String actual) {
        if (actual == null || actual.isBlank()) return 0.0;
        try {
            String judgePrompt = "你是一个 Prompt 评测裁判。\n" +
                    "用户输入: " + input + "\n" +
                    "期望输出: " + expected + "\n" +
                    "实际输出: " + (actual.length() > 1000 ? actual.substring(0, 1000) : actual) + "\n" +
                    "请从 0-10 打分，评估实际输出与期望的匹配程度。\n" +
                    "严格只返回一个数字，不要解释。";
            String judgeResp = modelCaller.callRaw("deepseek", judgePrompt);
            // 提取数字
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+(?:\\.\\d+)?").matcher(judgeResp);
            if (m.find()) {
                double score = Double.parseDouble(m.group());
                return Math.max(0, Math.min(10, score));
            }
            return 5.0; // 无法解析 → 中等分
        } catch (Exception e) {
            log.warn("LLM judge 失败: {}", e.getMessage());
            return 5.0;
        }
    }

    // ========= 辅助 =========

    List<Map<String, String>> parseTestSet(String content) {
        List<Map<String, String>> result = new ArrayList<>();
        if (content == null) return result;
        for (String line : content.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> m = objectMapper.readValue(line, Map.class);
                Map<String, String> tc = new HashMap<>();
                tc.put("input", String.valueOf(m.getOrDefault("input", "")));
                tc.put("expected", String.valueOf(m.getOrDefault("expected", "")));
                result.add(tc);
            } catch (Exception e) {
                log.warn("测试集行解析失败: {}", line);
            }
        }
        return result;
    }

    List<String> parseModels(String modelStr) {
        if (modelStr == null || modelStr.isBlank()) return List.of("deepseek");
        return Arrays.stream(modelStr.split("[,，]"))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
