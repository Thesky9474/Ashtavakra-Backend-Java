package com.wisdom.ashtavakra.controller;

import com.wisdom.ashtavakra.dto.ChatbotDto;
import com.wisdom.ashtavakra.service.ChatbotService;

import com.wisdom.ashtavakra.model.User;
import com.wisdom.ashtavakra.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/ask-gemini")
    public ResponseEntity<ChatbotDto.ChatResponse> ask(@RequestBody ChatbotDto.ChatRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        // Get User ID from email (username)
        // Ideally, UserDetails should have the ID, but standard UserDetails doesn't.
        // We can fetch user or customize UserDetails.
        // For efficiency, we can cache or just fetch.

        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email).orElseThrow();

        String reply = chatbotService.processChat(user.getId(), request.getMessage());
        return ResponseEntity.ok(new ChatbotDto.ChatResponse(reply));
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email).orElseThrow();

        return ResponseEntity.ok(chatbotService.getChatHistory(user.getId(), page, limit));
    }
}
