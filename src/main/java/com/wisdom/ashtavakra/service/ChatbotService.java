package com.wisdom.ashtavakra.service;

import com.wisdom.ashtavakra.dto.ChatbotDto;
import com.wisdom.ashtavakra.model.ChatLog;
import com.wisdom.ashtavakra.model.ChatMessage;
import com.wisdom.ashtavakra.repository.ChatLogRepository;
import com.wisdom.ashtavakra.repository.ChatMessageRepository;
import com.wisdom.ashtavakra.util.PromptBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ChatbotService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ChatLogRepository chatLogRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Value("${wisdom.api.python-url}")
    private String pythonApiUrl;

    @Value("${wisdom.api.google-key}")
    private String googleApiKey;

    public String processChat(String userId, String message) {
        // 1. Call Python RAG Server
        String ragUrl = pythonApiUrl + "/rag/rag/query";
        ChatbotDto.RagQueryRequest ragRequest = new ChatbotDto.RagQueryRequest(message);

        System.out.println("Calling RAG: " + ragUrl);
        ChatbotDto.RagQueryResponse ragResponse = restTemplate.postForObject(ragUrl, ragRequest,
                ChatbotDto.RagQueryResponse.class);

        List<Map<String, Object>> verses = (ragResponse != null) ? ragResponse.getResults() : Collections.emptyList();

        // 2. Build Prompt
        String prompt = PromptBuilder.buildPrompt(message, verses);

        // 3. Call Gemini API
        String geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key="
                + googleApiKey;

        ChatbotDto.GeminiRequest.Part part = new ChatbotDto.GeminiRequest.Part(prompt);
        ChatbotDto.GeminiRequest.Content content = new ChatbotDto.GeminiRequest.Content(
                Collections.singletonList(part));
        ChatbotDto.GeminiRequest geminiRequest = new ChatbotDto.GeminiRequest(Collections.singletonList(content));

        ChatbotDto.GeminiResponse geminiResponse = restTemplate.postForObject(geminiUrl, geminiRequest,
                ChatbotDto.GeminiResponse.class);

        String reply = "🧘 Gemini is silent...";
        if (geminiResponse != null && geminiResponse.getCandidates() != null
                && !geminiResponse.getCandidates().isEmpty()) {
            reply = geminiResponse.getCandidates().get(0).getContent().getParts().get(0).getText();
        }

        // 4. Save to DB
        if (!reply.equals("🧘 Gemini is silent...")) {
            saveChatLog(userId, message, reply, verses);
            saveChatMessage(userId, "user", message);
            saveChatMessage(userId, "bot", reply);
        }

        return reply;
    }

    private void saveChatLog(String userId, String prompt, String response, List<Map<String, Object>> verses) {
        ChatLog log = new ChatLog();
        log.setUserId(userId);
        log.setPrompt(prompt);
        log.setResponse(response);
        log.setMatchedVerses(verses);
        chatLogRepository.save(log);
    }

    private void saveChatMessage(String userId, String role, String text) {
        ChatMessage msg = new ChatMessage();
        msg.setUser(userId);
        msg.setRole(role);
        msg.setText(text);
        chatMessageRepository.save(msg);
    }

    public Map<String, Object> getChatHistory(String userId, int page, int limit) {
        // The Node.js logic was: skip = (page - 1) * limit
        // Spring Data PageRequest is 0-indexed for page number.
        // Node.js page defaults to 1.
        // So we use page - 1.

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        // Note: Node.js fetched limit + 1 to check hasMore.
        // Spring Page object has .hasNext() which is convenient, but we can stick to
        // standard logic.
        // Or better, let's use Page object capabilities.

        Page<ChatMessage> messagePage = chatMessageRepository.findByUser(userId, pageable);

        // We need to reverse the list because we sorted by desc ("newest first") for
        // pagination,
        // but frontend probably wants chronological order for display?
        // Node.js code: res.json({ messages: messages.reverse(), hasMore });
        // Yes, it reverses it back.

        List<ChatMessage> messages = new java.util.ArrayList<>(messagePage.getContent());
        Collections.reverse(messages);

        return Map.of(
                "messages", messages,
                "hasMore", messagePage.hasNext());
    }
}
