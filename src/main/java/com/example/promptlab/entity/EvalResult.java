package com.example.promptlab.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "eval_results")
public class EvalResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "eval_run_id")
    private Long evalRunId;

    /** 是评测集中的第几条 */
    private Integer indexNum;

    @Column(name = "model_used")
    private String modelUsed;

    @Column(columnDefinition = "TEXT")
    private String input;

    @Column(columnDefinition = "TEXT")
    private String expected;

    @Column(columnDefinition = "TEXT")
    private String actual;

    /** JSON 能否解析 */
    private Boolean jsonValid;

    /** 关键词覆盖率 0-1 */
    private Double keywordCoverage;

    /** LLM-as-judge 评分 0-10 */
    private Double llmJudgeScore;

    /** 综合分 0-100 */
    private Double score;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public EvalResult() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id, evalRunId;
        private Integer indexNum;
        private String modelUsed, input, expected, actual;
        private Boolean jsonValid;
        private Double keywordCoverage, llmJudgeScore, score;
        private LocalDateTime createdAt;
        public Builder id(Long v) { this.id = v; return this; }
        public Builder evalRunId(Long v) { this.evalRunId = v; return this; }
        public Builder indexNum(Integer v) { this.indexNum = v; return this; }
        public Builder modelUsed(String v) { this.modelUsed = v; return this; }
        public Builder input(String v) { this.input = v; return this; }
        public Builder expected(String v) { this.expected = v; return this; }
        public Builder actual(String v) { this.actual = v; return this; }
        public Builder jsonValid(Boolean v) { this.jsonValid = v; return this; }
        public Builder keywordCoverage(Double v) { this.keywordCoverage = v; return this; }
        public Builder llmJudgeScore(Double v) { this.llmJudgeScore = v; return this; }
        public Builder score(Double v) { this.score = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public EvalResult build() {
            EvalResult e = new EvalResult();
            e.id = id; e.evalRunId = evalRunId; e.indexNum = indexNum; e.modelUsed = modelUsed;
            e.input = input; e.expected = expected; e.actual = actual;
            e.jsonValid = jsonValid; e.keywordCoverage = keywordCoverage;
            e.llmJudgeScore = llmJudgeScore; e.score = score; e.createdAt = createdAt;
            return e;
        }
    }

    // getter/setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEvalRunId() { return evalRunId; }
    public void setEvalRunId(Long evalRunId) { this.evalRunId = evalRunId; }
    public Integer getIndexNum() { return indexNum; }
    public void setIndexNum(Integer indexNum) { this.indexNum = indexNum; }
    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }
    public String getInput() { return input; }
    public void setInput(String input) { this.input = input; }
    public String getExpected() { return expected; }
    public void setExpected(String expected) { this.expected = expected; }
    public String getActual() { return actual; }
    public void setActual(String actual) { this.actual = actual; }
    public Boolean getJsonValid() { return jsonValid; }
    public void setJsonValid(Boolean jsonValid) { this.jsonValid = jsonValid; }
    public Double getKeywordCoverage() { return keywordCoverage; }
    public void setKeywordCoverage(Double keywordCoverage) { this.keywordCoverage = keywordCoverage; }
    public Double getLlmJudgeScore() { return llmJudgeScore; }
    public void setLlmJudgeScore(Double llmJudgeScore) { this.llmJudgeScore = llmJudgeScore; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
