package com.wisdom.ashtavakra.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "tags")
public class Tag {
    @Id
    private String id;

    private String name;

    private List<String> verses; // List of verse numbers like ["1.1", "1.2"]
}
