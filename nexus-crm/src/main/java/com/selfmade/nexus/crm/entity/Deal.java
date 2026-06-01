package com.selfmade.nexus.crm.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A sales deal in the CRM pipeline.
 *
 * <p>When a deal changes stage, a Kafka event is published to {@code nexus.deal.events}
 * so the AI service can trigger enrichment, the notification service can alert the owner,
 * and the analytics service can update pipeline metrics — all without tight coupling.
 */
@Entity
@Table(name = "deals")
@Data
public class Deal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String ownerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id")
    private Contact contact;

    @Column(nullable = false, length = 255)
    private String title;

    private String description;

    @Column(precision = 15, scale = 2)
    private BigDecimal value;

    @Column(length = 3)
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DealStage stage = DealStage.PROSPECTING;

    private LocalDate expectedCloseDate;

    /** 0–100 probability of closing */
    private Integer probability;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum DealStage {
        PROSPECTING,
        QUALIFICATION,
        PROPOSAL,
        NEGOTIATION,
        CLOSED_WON,
        CLOSED_LOST
    }
}
