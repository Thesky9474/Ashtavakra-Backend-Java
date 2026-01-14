package com.wisdom.ashtavakra.controller;

import com.wisdom.ashtavakra.model.Tag;
import com.wisdom.ashtavakra.model.Verse;
import com.wisdom.ashtavakra.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping("/")
    public ResponseEntity<List<Tag>> getAllTags() {
        return ResponseEntity.ok(tagService.getAllTags());
    }

    @GetMapping("/tags/{tag}")
    public ResponseEntity<?> getVersesByTag(
            @PathVariable String tag,
            @RequestParam(required = false) Integer limit) {
        try {
            return ResponseEntity.ok(tagService.getVersesByTag(tag, limit));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
