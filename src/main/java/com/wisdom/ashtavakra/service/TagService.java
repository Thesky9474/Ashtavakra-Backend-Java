package com.wisdom.ashtavakra.service;

import com.wisdom.ashtavakra.model.Tag;
import com.wisdom.ashtavakra.model.Verse;
import com.wisdom.ashtavakra.repository.TagRepository;
import com.wisdom.ashtavakra.repository.VerseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private VerseRepository verseRepository;

    private boolean isGuest() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal());
    }

    private static final List<String> GUEST_TAGS = Arrays.asList("Knowledge", "Liberation", "Renunciation");

    public List<Tag> getAllTags() {
        List<Tag> tags = tagRepository.findAll();
        if (isGuest()) {
            // Python logic: return first 3.
            // Better logic: return only GUEST_TAGS or limit to 3.
            return tags.stream().limit(3).toList();
        }
        return tags;
    }

    public List<Verse> getVersesByTag(String tagName, Integer limit) {
        if (isGuest()) {
            if (!GUEST_TAGS.contains(tagName)) {
                throw new RuntimeException("Login required for this theme");
            }
            if (limit == null || limit > 3) {
                limit = 3;
            }
        }

        Tag tag = tagRepository.findByName(tagName)
                .orElseThrow(() -> new RuntimeException("Tag '" + tagName + "' not found"));

        List<String> verseNumbers = tag.getVerses();
        if (verseNumbers == null || verseNumbers.isEmpty()) {
            throw new RuntimeException("No verses found for tag '" + tagName + "'");
        }

        // Fetch verses
        List<Verse> verses = verseRepository.findByVerseNumberIn(verseNumbers);

        if (limit != null && limit > 0) {
            return verses.stream().limit(limit).toList();
        }
        return verses;
    }
}
