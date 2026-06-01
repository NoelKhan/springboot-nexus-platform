package com.selfmade.nexus.journal.document;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB document for journal entries.
 *
 * <p>Why MongoDB here?
 * <ul>
 *   <li>Journal content is semi-structured and variable — mood, weather context, multimedia references</li>
 *   <li>Schema evolution is painless (new fields added without ALTER TABLE)</li>
 *   <li>MongoDB's text index provides built-in relevance-ranked full-text search</li>
 *   <li>Aggregation pipeline can calculate mood trends, word counts, streaks</li>
 * </ul>
 */
@Document(collection = "journal_entries")
@Data
public class JournalEntry {

    @Id
    private String id;

    /** Owner — comes from the JWT subject forwarded by the gateway */
    private String userId;

    @TextIndexed(weight = 3)
    private String title;

    @TextIndexed(weight = 1)
    private String content;

    private List<String> tags = new ArrayList<>();

    private MoodType mood;

    /** Environmental snapshot at time of writing — sourced from IoT service */
    private EnvironmentContext environment;

    private boolean isPrivate = true;

    private List<String> attachmentUrls = new ArrayList<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // ─── Embedded value objects ──────────────────────────────────────────────

    public enum MoodType {
        GREAT, GOOD, NEUTRAL, LOW, ANXIOUS, EXCITED, REFLECTIVE
    }

    /**
     * Snapshot of ambient sensor data at time of writing.
     * Populated by the IoT service via event-driven enrichment.
     */
    public record EnvironmentContext(
            Double temperatureCelsius,
            Double humidityPercent,
            Integer lightLux,
            String weatherDescription
    ) {}
}
