package com.aiassistant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${groq.api.key:}")
    private String groqApiKey;

    public String chat(String userMessage, String context) {
        if (groqApiKey == null || groqApiKey.isEmpty()) {
            return "❌ No AI key configured. Add groq.api.key=YOUR_KEY to application.properties.";
        }
        try {
            return callGroq(userMessage, context);
        } catch (Exception e) {
            return "❌ AI error: " + e.getMessage();
        }
    }

    private String callGroq(String userMessage, String context) {
        // Build prompt
        String prompt = """
        You are a helpful personal assistant that manages the user's NOTES and TASKS.

        You receive a CONTEXT block that lists some of the user's recent notes and open tasks.
        Use this context whenever it helps answer the user's question, but do not invent notes or tasks
        that are not in the context.

        CONTEXT:
        %s

        USER:
        %s
        """.formatted(context, userMessage);

        Map<String, Object> body = Map.of(
                // OLD (decommissioned):
                // "model", "llama3-8b-8192",
                // NEW (supported, general-purpose chat model):
                "model", "llama-3.1-8b-instant",
                "temperature", 0.7,
                "max_tokens", 500,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a helpful assistant."),
                        Map.of("role", "user", "content", prompt)
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                "https://api.groq.com/openai/v1/chat/completions",
                HttpMethod.POST,
                entity,
                Map.class
        );

        Map<?, ?> respBody = response.getBody();
        if (respBody == null) {
            return "❌ Empty AI response.";
        }

        List<?> choices = (List<?>) respBody.get("choices");
        if (choices == null || choices.isEmpty()) {
            return "❌ AI returned no choices.";
        }

        Map<?, ?> choice0 = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) choice0.get("message");
        Object content = message.get("content");
        return content != null ? content.toString() : "❌ AI response had no content.";
    }
}