package com.example.promptlab.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 多模型统一调用（策略模式）
 * 支持：deepseek / qwen / doubao
 * 没配 Key → 返回 mock 输出（MVP 开发模式）
 */
@Service
public class ModelCaller {

    private static final Logger log = LoggerFactory.getLogger(ModelCaller.class);

    private final RestTemplate restTemplate;

    @Value("${models.deepseek.api-key:}")
    private String deepseekKey;
    @Value("${models.deepseek.api-url:}")
    private String deepseekUrl;
    @Value("${models.deepseek.model:deepseek-chat}")
    private String deepseekModel;

    @Value("${models.qwen.api-key:}")
    private String qwenKey;
    @Value("${models.qwen.api-url:}")
    private String qwenUrl;
    @Value("${models.qwen.model:qwen-max}")
    private String qwenModel;

    @Value("${models.doubao.api-key:}")
    private String doubaoKey;
    @Value("${models.doubao.api-url:}")
    private String doubaoUrl;
    @Value("${models.doubao.model:doubao-pro-4k}")
    private String doubaoModel;

    public ModelCaller(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /** 调用指定模型，返回原始文本输出 */
    public String call(String modelKey, String promptTemplate, Map<String, String> variables) {
        String filled = fillTemplate(promptTemplate, variables);
        return callRaw(modelKey, filled);
    }

    public String callRaw(String modelKey, String userPrompt) {
        ModelConfig cfg = getConfig(modelKey);
        if (cfg == null || cfg.apiKey == null || cfg.apiKey.isBlank()) {
            log.warn("模型 {} 未配置 API Key，返回 mock 输出", modelKey);
            return mockOutput(userPrompt);
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + cfg.apiKey);

            Map<String, Object> msg = new HashMap<>();
            msg.put("role", "user");
            msg.put("content", userPrompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", cfg.model);
            body.put("messages", List.of(msg));
            body.put("temperature", 0.3);

            HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
            ResponseEntity<Map> resp = restTemplate.postForEntity(cfg.url, req, Map.class);

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Object choices = resp.getBody().get("choices");
                if (choices instanceof List<?> list && !list.isEmpty()) {
                    Object m = ((Map<?, ?>) list.get(0)).get("message");
                    if (m instanceof Map<?, ?> mm) {
                        Object content = mm.get("content");
                        return content != null ? content.toString() : "";
                    }
                }
            }
            log.warn("模型 {} 返回异常状态 {}，回退 mock", modelKey, resp.getStatusCode());
            return mockOutput(userPrompt);
        } catch (Exception e) {
            log.error("模型 {} 调用失败: {}，回退 mock", modelKey, e.getMessage());
            return mockOutput(userPrompt);
        }
    }

    private ModelConfig getConfig(String key) {
        return switch (key.toLowerCase()) {
            case "deepseek" -> new ModelConfig(deepseekKey, deepseekUrl, deepseekModel);
            case "qwen", "tongyi" -> new ModelConfig(qwenKey, qwenUrl, qwenModel);
            case "doubao", "volces" -> new ModelConfig(doubaoKey, doubaoUrl, doubaoModel);
            default -> null;
        };
    }

    private String fillTemplate(String template, Map<String, String> vars) {
        if (template == null) return "";
        String result = template;
        if (vars != null) {
            for (Map.Entry<String, String> e : vars.entrySet()) {
                result = result.replace("{{" + e.getKey() + "}}", e.getValue() != null ? e.getValue() : "");
            }
        }
        return result;
    }

    private String mockOutput(String userPrompt) {
        // 简单的 mock：模拟一个 JSON 输出
        String input = userPrompt.length() > 30 ? userPrompt.substring(0, 30) + "..." : userPrompt;
        return "{\"result\":\"mock response for: " + input.replace("\"", "") + "\", \"confidence\":0.85}";
    }

    public Set<String> getAvailableModels() {
        Set<String> models = new LinkedHashSet<>();
        if (deepseekKey != null && !deepseekKey.isBlank()) models.add("deepseek");
        models.add("qwen");    // 没 Key 也可以用 mock
        models.add("doubao");
        return models;
    }

    private static class ModelConfig {
        final String apiKey, url, model;
        ModelConfig(String apiKey, String url, String model) {
            this.apiKey = apiKey; this.url = url; this.model = model;
        }
    }
}
