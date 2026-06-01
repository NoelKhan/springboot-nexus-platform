package com.selfmade.nexus.journal.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity for structured notes stored in PostgreSQL.
 *
 * <p>Why PostgreSQL here (vs MongoDB)?
 * <ul>
 *   <li>Notes belong to notebooks — relational hierarchy is natural with JPA</li>
 *   <li>ACID guarantees matter when moving notes between notebooks</li>
 *   <li>Complex queries (count pinned notes per notebook, sort by status) are cleaner in SQL</li>
 * </ul>
 *
 * <p>This demonstrates Spring's ability to use multiple databases in the same service:
 * {@code @EnableJpaRepositories} pointing to the {@code entity} package and
 * {@code @EnableMongoRepositories} pointing to the {@code document} package.
 */
@Entity
@Table(name = "notes")
@Data
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    /** Foreign key to a notebook — simple String to avoid cross-DB join complexity */
    private String notebookId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NoteStatus status = NoteStatus.ACTIVE;

    private boolean pinned = false;

    /** Order within the notebook, for manual drag-and-drop ordering */
    private int sortOrder = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum NoteStatus { ACTIVE, ARCHIVED, DELETED }
}
