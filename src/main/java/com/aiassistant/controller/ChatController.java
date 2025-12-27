package com.aiassistant.controller;

import com.aiassistant.service.AiService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final AiService aiService;

    public ChatController(AiService aiService) {
        this.aiService = aiService;
    }

    public record ChatRequest(@NotBlank String message) {}
    public record ChatResponse(String reply) {}

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String context = "User is chatting with personal assistant that can manage notes and tasks.";
        String aiResponse = aiService.chat(request.message(), context);
        return ResponseEntity.ok(new ChatResponse(aiResponse));
    }
}