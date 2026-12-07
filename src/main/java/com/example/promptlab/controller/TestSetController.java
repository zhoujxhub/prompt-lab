package com.example.promptlab.controller;

import com.example.promptlab.entity.TestSet;
import com.example.promptlab.repository.TestSetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/testsets")
public class TestSetController {

    private final TestSetRepository repo;
    private final ObjectMapper om;

    public TestSetController(TestSetRepository repo, ObjectMapper om) {
        this.repo = repo; this.om = om;
    }

    /** 创建测试集：JSONL 格式（每行 {"input":"...", "expected":"..."}） */
    @PostMapping
    public TestSet create(@RequestBody Map<String, Object> body) {
        String content;
        Integer size = 0;

        if (body.containsKey("content")) {
            content = (String) body.get("content");
        } else if (body.containsKey("cases")) {
            // 数组格式 → 转 JSONL
            try {
                Object cases = body.get("cases");
                StringBuilder sb = new StringBuilder();
                for (Object c : (List<?>) cases) {
                    sb.append(om.writeValueAsString(c)).append("\n");
                }
                content = sb.toString();
                size = ((List<?>) cases).size();
            } catch (Exception e) {
                throw new IllegalArgumentException("cases 格式错误");
            }
        } else {
            throw new IllegalArgumentException("需要 content 或 cases 字段");
        }

        if (size == 0 && content != null) {
            size = content.split("\n").length;
        }

        TestSet t = TestSet.builder()
                .name((String) body.get("name"))
                .content(content)
                .size(size)
                .createdAt(LocalDateTime.now())
                .build();
        return repo.save(t);
    }

    @GetMapping
    public List<TestSet> list() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        TestSet t = repo.findById(id).orElseThrow();
        // 返回时不泄露完整 content（太长）
        Map<String, Object> result = new HashMap<>();
        result.put("id", t.getId());
        result.put("name", t.getName());
        result.put("size", t.getSize());
        result.put("createdAt", t.getCreatedAt());
        return ResponseEntity.ok(result);
    }
}
