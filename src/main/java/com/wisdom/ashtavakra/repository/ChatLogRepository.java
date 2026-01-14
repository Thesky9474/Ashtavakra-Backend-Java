package com.wisdom.ashtavakra.repository;

import com.wisdom.ashtavakra.model.ChatLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatLogRepository extends MongoRepository<ChatLog, String> {
}
