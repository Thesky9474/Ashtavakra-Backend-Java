package com.wisdom.ashtavakra.controller;

import com.wisdom.ashtavakra.model.Verse;
import com.wisdom.ashtavakra.service.VerseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/verses")
public class VerseController {

    @Autowired
    private VerseService verseService;

    @GetMapping("/random")
    public ResponseEntity<?> getRandomVerse() {
        try {
            return ResponseEntity.ok(verseService.getRandomVerse());
        } catch (Exception e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @GetMapping("/chapters")
    public ResponseEntity<List<Integer>> getAllChapters() {
        return ResponseEntity.ok(verseService.getAllChapters());
    }

    @GetMapping("/chapter/{chapter}")
    public ResponseEntity<?> getVersesByChapter(
            @PathVariable int chapter,
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            // Convert skip to page number roughly
            int page = skip / limit;
            return ResponseEntity.ok(verseService.getVersesByChapter(chapter, page, limit));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @GetMapping("/verse_number/{verseNumber}")
    public ResponseEntity<?> getByVerseNumber(@PathVariable String verseNumber) {
        try {
            return ResponseEntity.ok(verseService.getByVerseNumber(verseNumber));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Not available")) {
                return ResponseEntity.ok().body("{\"message\": \"Not available for guest users\"}");
            }
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @GetMapping("/")
    public ResponseEntity<List<Verse>> getAllVerses(
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "50") int limit) {
        int page = skip / limit;
        return ResponseEntity.ok(verseService.getAllVerses(page, limit));
    }
}
