package com.example.promptlab.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_sets")
public class TestSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** JSONL 内容：每行 {"input":"...", "expected":"..."} */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private Integer size;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public TestSet() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private String name; private String content; private Integer size; private LocalDateTime createdAt;
        public Builder id(Long v) { this.id = v; return this; }
        public Builder name(String v) { this.name = v; return this; }
        public Builder content(String v) { this.content = v; return this; }
        public Builder size(Integer v) { this.size = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public TestSet build() {
            TestSet t = new TestSet();
            t.id = id; t.name = name; t.content = content; t.size = size; t.createdAt = createdAt;
            return t;
        }
    }
}
