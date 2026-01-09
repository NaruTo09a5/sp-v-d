package com.demo.controller;

import com.demo.service.HealthAiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@CrossOrigin
public class AiChatController {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/generate";

    @Autowired
    private HealthAiService healthAiService;

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> body) {

        try {
            String question = body.get("question").toString();
            Integer residentId = Integer.valueOf(body.get("residentId").toString());

            String prompt = question;

            // ⭐ 健康相关问题 → 注入数据库数据
            if (isHealthQuestion(question)) {
                Map<String, Object> health =
                        healthAiService.getLatestHealth(residentId);

                prompt = buildHealthPrompt(question, health);
            }

            // 4️⃣ 调用 Ollama API 获取 AI 回答
            String answer = callOllama(prompt);

            return ResponseEntity.ok(
                    Map.of("code", 200, "data", answer)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(
                    Map.of("code", 500, "msg", "AI 服务异常")
            );
        }
    }

    /**
     * 判断问题是否为健康类问题
     */
    private boolean isHealthQuestion(String q) {
        return q.contains("血压")
                || q.contains("血糖")
                || q.contains("心率")
                || q.contains("健康")
                || q.contains("身体");
    }

    /**
     * 拼接健康数据的提示词
     */
    private String buildHealthPrompt(String question, Map<String, Object> h) {
        return """
你是一名智慧养老系统中的健康助手，
请用温和、关心老人的语气回答问题。

【当前健康数据】
血压：%s
血糖：%s
心率：%s

【老人提问】
%s

请给出通俗、易懂的建议，不要使用专业医学术语。
""".formatted(
                h.get("bloodPressure"),
                h.get("bloodSugar"),
                h.get("heartRate"),
                question
        );
    }

    /**
     * 调用 Ollama API 获取回答
     */
    private String callOllama(String prompt) throws Exception {

        // 创建 RestTemplate，设置超时等
        RestTemplate restTemplate = new RestTemplateBuilder()
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(120))
                .build();

        Map<String, Object> req = new HashMap<>();
        req.put("model", "qwen2.5:0.5b");
        req.put("prompt", prompt);
        req.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(req, headers);

        // 调用 Ollama API
        String raw = restTemplate.postForObject(
                OLLAMA_URL,
                entity,
                String.class
        );

        // 解析返回的 JSON
        ObjectMapper mapper = new ObjectMapper();
        JsonNode json = mapper.readTree(raw);

        // 返回 AI 的回应内容
        return json.has("response")
                ? json.get("response").asText()
                : "暂时无法回答该问题";
    }
}
