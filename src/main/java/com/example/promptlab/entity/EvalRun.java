package com.example.promptlab.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "eval_runs")
public class EvalRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prompt_id")
    private Long promptId;

    @Column(name = "test_set_id")
    private Long testSetId;

    /** 模型列表，逗号分隔：deepseek,qwen,doubao */
    private String model;

    /** 组合模式：single / multi */
    private String mode;

    /** pending / running / done / failed */
    private String status;

    private Integer total;

    /** 平均综合分 0-100 */
    private Double score;

    @Column(name = "json_valid_rate")
    private Double jsonValidRate;

    @Column(name = "keyword_rate")
    private Double keywordRate;

    @Column(name = "llm_judge_score")
    private Double llmJudgeScore;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "error_msg", columnDefinition = "TEXT")
    private String errorMsg;

    public EvalRun() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id, promptId, testSetId;
        private String model, mode, status;
        private Integer total;
        private Double score, jsonValidRate, keywordRate, llmJudgeScore;
        private LocalDateTime startedAt, finishedAt;
        private String errorMsg;
        public Builder id(Long v) { this.id = v; return this; }
        public Builder promptId(Long v) { this.promptId = v; return this; }
        public Builder testSetId(Long v) { this.testSetId = v; return this; }
        public Builder model(String v) { this.model = v; return this; }
        public Builder mode(String v) { this.mode = v; return this; }
        public Builder status(String v) { this.status = v; return this; }
        public Builder total(Integer v) { this.total = v; return this; }
        public Builder score(Double v) { this.score = v; return this; }
        public Builder jsonValidRate(Double v) { this.jsonValidRate = v; return this; }
        public Builder keywordRate(Double v) { this.keywordRate = v; return this; }
        public Builder llmJudgeScore(Double v) { this.llmJudgeScore = v; return this; }
        public Builder startedAt(LocalDateTime v) { this.startedAt = v; return this; }
        public Builder finishedAt(LocalDateTime v) { this.finishedAt = v; return this; }
        public Builder errorMsg(String v) { this.errorMsg = v; return this; }
        public EvalRun build() {
            EvalRun e = new EvalRun();
            e.id = id; e.promptId = promptId; e.testSetId = testSetId;
            e.model = model; e.mode = mode; e.status = status;
            e.total = total; e.score = score;
            e.jsonValidRate = jsonValidRate; e.keywordRate = keywordRate; e.llmJudgeScore = llmJudgeScore;
            e.startedAt = startedAt; e.finishedAt = finishedAt; e.errorMsg = errorMsg;
            return e;
        }
    }

    // ====== getter/setter ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPromptId() { return promptId; }
    public void setPromptId(Long promptId) { this.promptId = promptId; }
    public Long getTestSetId() { return testSetId; }
    public void setTestSetId(Long testSetId) { this.testSetId = testSetId; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public Double getJsonValidRate() { return jsonValidRate; }
    public void setJsonValidRate(Double jsonValidRate) { this.jsonValidRate = jsonValidRate; }
    public Double getKeywordRate() { return keywordRate; }
    public void setKeywordRate(Double keywordRate) { this.keywordRate = keywordRate; }
    public Double getLlmJudgeScore() { return llmJudgeScore; }
    public void setLlmJudgeScore(Double llmJudgeScore) { this.llmJudgeScore = llmJudgeScore; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getFinishedAt() { return finishedAt; }
    public void setFinishedAt(LocalDateTime finishedAt) { this.finishedAt = finishedAt; }
    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }
}
