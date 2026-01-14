package com.wisdom.ashtavakra.service;

import com.wisdom.ashtavakra.model.Verse;
import com.wisdom.ashtavakra.repository.VerseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class VerseService {

    @Autowired
    private VerseRepository verseRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    private boolean isGuest() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal());
    }

    public Verse getRandomVerse() {
        return verseRepository.findRandomVerse()
                .orElseThrow(() -> new RuntimeException("No verses found"));
    }

    public List<Integer> getAllChapters() {
        if (isGuest()) {
            return Collections.singletonList(1);
        }
        List<Integer> chapters = mongoTemplate.findDistinct("chapter", Verse.class, Integer.class);
        Collections.sort(chapters);
        return chapters;
    }

    public List<Verse> getVersesByChapter(int chapter, int page, int size) {
        if (isGuest() && chapter != 1) {
            throw new RuntimeException("Login required to view other chapters");
        }
        // If guest requested a limit > 5 for chapter 1, we could restrict it,
        // but the Python code actually just restricts the list.
        // Python: if role == "guest": limit = 5
        if (isGuest() && size > 5) {
            size = 5;
        }

        Pageable pageable = PageRequest.of(page, size);
        return verseRepository.findByChapter(chapter, pageable).getContent();
    }

    public Verse getByVerseNumber(String verseNumber) {
        Verse verse = verseRepository.findByVerseNumber(verseNumber)
                .orElseThrow(() -> new RuntimeException("Verse not found"));

        if (isGuest() && verse.getChapter() != 1) {
            throw new RuntimeException("Not available for guest users");
        }
        return verse;
    }

    public List<Verse> getAllVerses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Verse> verses = verseRepository.findAll(pageable).getContent();

        if (isGuest()) {
            return verses.stream()
                    .filter(v -> v.getChapter() == 1)
                    .limit(5)
                    .toList();
        }
        return verses;
    }
}
