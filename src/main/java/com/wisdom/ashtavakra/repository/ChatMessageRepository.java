package com.wisdom.ashtavakra.repository;

import com.wisdom.ashtavakra.model.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    Page<ChatMessage> findByUser(String userId, Pageable pageable);
}
