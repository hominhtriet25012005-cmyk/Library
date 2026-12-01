package com.library.controller;

import com.library.payload.request.ChatMessageRequest;
import com.library.service.ChatbotService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {
    private final ChatbotService chatbot;

    public ChatbotController(ChatbotService chatbot) {
        this.chatbot = chatbot;
    }

    @GetMapping("/availability")
    public Map<String, Boolean> availability() {
        return Map.of("enabled", chatbot.isAvailable());
    }

    @PostMapping("/message")
    public ResponseEntity<?> reply(@RequestBody ChatMessageRequest request, HttpServletRequest servletRequest) {
        try {
            return ResponseEntity.ok(chatbot.reply(request, servletRequest.getRemoteAddr()));
        } catch (ChatbotService.Failure failure) {
            return ResponseEntity.status(failure.status()).body(Map.of("message", failure.getMessage()));
        }
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> invalidJson() {
        return ResponseEntity.badRequest().body(Map.of("message", "Nội dung yêu cầu không hợp lệ."));
    }
}
