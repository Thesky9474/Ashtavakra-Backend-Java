package com.wisdom.ashtavakra.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@Document(collection = "verses")
public class Verse {
    @Id
    private String id;

    @Field("verse_number")
    private String verseNumber; // e.g., "1.1"

    private String english;
    private String sanskrit;
    private String transliteration;
    private String commentary;

    private Integer chapter;

    private List<String> tags;

    @Field("audio_url")
    private String audioUrl;
}
