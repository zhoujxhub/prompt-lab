package com.example.promptlab.controller;

import com.example.promptlab.entity.Prompt;
import com.example.promptlab.repository.PromptRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prompts")
public class PromptController {

    private final PromptRepository repo;

    public PromptController(PromptRepository repo) {
        this.repo = repo;
    }

    /** 创建 Prompt 模板 */
    @PostMapping
    public Prompt create(@RequestBody Map<String, String> body) {
        Prompt p = Prompt.builder()
                .name(body.get("name"))
                .template(body.get("template"))
                .version(1)
                .description(body.get("description"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return repo.save(p);
    }

    /** 列出所有 Prompt（按 name+version 倒序） */
    @GetMapping
    public List<Prompt> list() {
        return repo.findAll();
    }

    /** 详情 */
    @GetMapping("/{id}")
    public Prompt get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    /** 更新 Prompt（自动版本+1） */
    @PostMapping("/{id}")
    public Prompt update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Prompt existing = repo.findById(id).orElseThrow();
        Prompt p = Prompt.builder()
                .name(existing.getName())
                .template(body.getOrDefault("template", existing.getTemplate()))
                .version(existing.getVersion() + 1)
                .description(body.getOrDefault("description", existing.getDescription()))
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        return repo.save(p);
    }
}
