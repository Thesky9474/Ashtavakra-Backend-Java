package com.wisdom.ashtavakra.repository;

import com.wisdom.ashtavakra.model.Verse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VerseRepository extends MongoRepository<Verse, String> {

    @Aggregation(pipeline = { "{ $sample: { size: 1 } }" })
    Optional<Verse> findRandomVerse();

    @Query(value = "{}", fields = "{ 'chapter' : 1 }")
    List<Verse> findAllChapters();

    // Spring Data MongoDB distinct support usually requires MongoTemplate,
    // but we can just use a custom query or handle it in service.
    // Actually, finding distinct chapters is better done via MongoTemplate in
    // Service
    // but for now let's just use standard methods.

    Page<Verse> findByChapter(Integer chapter, Pageable pageable);

    Optional<Verse> findByVerseNumber(String verseNumber);

    List<Verse> findByVerseNumberIn(List<String> verseNumbers);

    Page<Verse> findAll(Pageable pageable);
}
