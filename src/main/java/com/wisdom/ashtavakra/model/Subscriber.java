package com.wisdom.ashtavakra.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "subscribers")
public class Subscriber {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private LocalDateTime subscribedAt = LocalDateTime.now();
}
