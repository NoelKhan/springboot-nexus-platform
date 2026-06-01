package com.selfmade.nexus.journal.repository;

import com.selfmade.nexus.journal.document.JournalEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data MongoDB repository.
 *
 * <p>Demonstrates derived query methods, @Query with JSON, and pagination.
 * Spring Data auto-generates the implementation at startup.
 */
public interface JournalEntryRepository extends MongoRepository<JournalEntry, String> {

    /** All entries for a user, most recent first */
    Page<JournalEntry> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    /** Filter by tag — MongoDB $in query on array field */
    List<JournalEntry> findByUserIdAndTagsContaining(String userId, String tag);

    /** Filter by mood */
    List<JournalEntry> findByUserIdAndMood(String userId, JournalEntry.MoodType mood);

    /** Date range query — useful for "this week's entries" */
    @Query("{ 'userId': ?0, 'createdAt': { '$gte': ?1, '$lte': ?2 } }")
    List<JournalEntry> findByUserIdAndDateRange(String userId, LocalDateTime from, LocalDateTime to);

    /** Count for streak tracking (did user write today?) */
    boolean existsByUserIdAndCreatedAtBetween(String userId, LocalDateTime start, LocalDateTime end);

    long countByUserId(String userId);
}
