package com.example.promptlab.service;

import com.example.promptlab.entity.*;
import com.example.promptlab.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final EvalRunRepository runRepo;
    private final EvalResultRepository resultRepo;
    private final PromptRepository promptRepo;
    private final TestSetRepository testSetRepo;

    public ReportService(EvalRunRepository runRepo, EvalResultRepository resultRepo,
                         PromptRepository promptRepo, TestSetRepository testSetRepo) {
        this.runRepo = runRepo; this.resultRepo = resultRepo;
        this.promptRepo = promptRepo; this.testSetRepo = testSetRepo;
    }

    public String toMarkdown(Long evalRunId) {
        EvalRun run = runRepo.findById(evalRunId).orElseThrow();
        StringBuilder md = new StringBuilder();

        md.append("# Prompt 评测报告\n\n");
        md.append("| 字段 | 值 |\n|---|---|\n");
        md.append(String.format("| 评测 ID | %d |\n", run.getId()));
        md.append(String.format("| 状态 | %s |\n", run.getStatus()));
        md.append(String.format("| 模型 | %s |\n", run.getModel()));
        md.append(String.format("| 评测条数 | %d |\n", run.getTotal() != null ? run.getTotal() : 0));
        md.append(String.format("| 开始时间 | %s |\n", run.getStartedAt()));
        md.append(String.format("| 结束时间 | %s |\n", run.getFinishedAt()));

        md.append("\n## 综合评分\n\n");
        md.append("| 指标 | 分数 |\n|---|---|\n");
        md.append(String.format("| **综合分** | **%.1f** |\n", run.getScore() != null ? run.getScore() : 0));
        md.append(String.format("| JSON 有效率 | %.1f%% |\n", run.getJsonValidRate() != null ? run.getJsonValidRate() * 100 : 0));
        md.append(String.format("| 关键词覆盖率 | %.1f%% |\n", run.getKeywordRate() != null ? run.getKeywordRate() * 100 : 0));
        md.append(String.format("| LLM-as-judge | %.1f / 10 |\n", run.getLlmJudgeScore() != null ? run.getLlmJudgeScore() : 0));

        // 分组统计（按模型）
        md.append("\n## 分模型对比\n\n");
        List<EvalResult> allResults = resultRepo.findByEvalRunIdOrderByIndexNum(evalRunId);
        java.util.Map<String, java.util.List<EvalResult>> byModel = allResults.stream()
                .collect(java.util.stream.Collectors.groupingBy(EvalResult::getModelUsed));
        md.append("| 模型 | 条数 | JSON 有效 | 关键词覆盖 | LLM judge | 综合分 |\n");
        md.append("|---|---|---|---|---|---|\n");
        for (var entry : byModel.entrySet()) {
            java.util.List<EvalResult> rs = entry.getValue();
            double jsonRate = rs.stream().filter(r -> Boolean.TRUE.equals(r.getJsonValid())).count() * 100.0 / rs.size();
            double kwAvg = rs.stream().mapToDouble(r -> r.getKeywordCoverage() != null ? r.getKeywordCoverage() : 0).average().orElse(0);
            double judgeAvg = rs.stream().mapToDouble(r -> r.getLlmJudgeScore() != null ? r.getLlmJudgeScore() : 0).average().orElse(0);
            double scoreAvg = rs.stream().mapToDouble(r -> r.getScore() != null ? r.getScore() : 0).average().orElse(0);
            md.append(String.format("| %s | %d | %.0f%% | %.0f%% | %.1f | %.1f |\n",
                    entry.getKey(), rs.size(), jsonRate, kwAvg * 100, judgeAvg, scoreAvg));
        }

        // 失败样本 TOP 5
        md.append("\n## 低分样本 TOP 5\n\n");
        md.append("| # | 模型 | 输入 | 期望 | 实际 | 得分 |\n");
        md.append("|---|---|---|---|---|---|\n");
        allResults.stream()
                .sorted((a, b) -> Double.compare(b.getScore() != null ? b.getScore() : 0, a.getScore() != null ? a.getScore() : 0))
                .limit(5)
                .forEach(r -> {
                    md.append(String.format("| %d | %s | %s | %s | %s | %.1f |\n",
                            r.getIndexNum(), r.getModelUsed(),
                            truncate(r.getInput(), 30), truncate(r.getExpected(), 30),
                            truncate(r.getActual(), 40), r.getScore() != null ? r.getScore() : 0));
                });

        return md.toString();
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
