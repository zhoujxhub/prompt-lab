package com.example.promptlab.controller;

import com.example.promptlab.entity.EvalResult;
import com.example.promptlab.entity.EvalRun;
import com.example.promptlab.repository.EvalResultRepository;
import com.example.promptlab.repository.EvalRunRepository;
import com.example.promptlab.service.EvalService;
import com.example.promptlab.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eval")
public class EvalController {

    private final EvalRunRepository runRepo;
    private final EvalResultRepository resultRepo;
    private final EvalService evalService;
    private final ReportService reportService;

    public EvalController(EvalRunRepository runRepo, EvalResultRepository resultRepo,
                          EvalService evalService, ReportService reportService) {
        this.runRepo = runRepo; this.resultRepo = resultRepo;
        this.evalService = evalService; this.reportService = reportService;
    }

    /** 触发评测（异步） */
    @PostMapping("/run")
    public Map<String, Object> run(@RequestBody Map<String, Object> body) {
        EvalRun run = EvalRun.builder()
                .promptId(Long.valueOf(body.get("promptId").toString()))
                .testSetId(Long.valueOf(body.get("testSetId").toString()))
                .model((String) body.getOrDefault("model", "deepseek"))
                .mode("multi")
                .status("pending")
                .startedAt(LocalDateTime.now())
                .build();
        run = runRepo.save(run);

        evalService.runAsync(run.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("evalRunId", run.getId());
        result.put("status", "pending");
        result.put("message", "评测已触发，后台处理中");
        return result;
    }

    /** 评测列表 */
    @GetMapping
    public List<EvalRun> list() {
        return runRepo.findAllByOrderByIdDesc();
    }

    /** 单条状态 + 结果 */
    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        EvalRun run = runRepo.findById(id).orElseThrow();
        List<EvalResult> results = resultRepo.findByEvalRunIdOrderByIndexNum(id);

        Map<String, Object> response = new HashMap<>();
        response.put("evalRun", run);

        if ("done".equals(run.getStatus())) {
            response.put("results", results);
        } else {
            // 只返回前 5 条（处理中的中间结果）
            response.put("results", results.stream().limit(5).toList());
            response.put("resultsTotal", results.size());
        }
        return response;
    }

    /** 导出 Markdown 报告 */
    @GetMapping("/{id}/report.md")
    public ResponseEntity<byte[]> exportReport(@PathVariable Long id) {
        EvalRun run = runRepo.findById(id).orElseThrow();
        String md = reportService.toMarkdown(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "markdown"));
        headers.setContentDispositionFormData("attachment", "eval-report-" + run.getId() + ".md");
        return new ResponseEntity<>(md.getBytes(), headers, 200);
    }
}
