package com.selfmade.nexus.crm.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contacts")
@Data
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String ownerId;  // user who owns this contact

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(length = 100)
    private String lastName;

    @Column(length = 255)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(length = 255)
    private String company;

    @Column(length = 100)
    private String jobTitle;

    @Enumerated(EnumType.STRING)
    private ContactStatus status = ContactStatus.LEAD;

    /** Arbitrary tags (stored as JSON-like text; use @ElementCollection for proper modelling) */
    @ElementCollection
    @CollectionTable(name = "contact_tags", joinColumns = @JoinColumn(name = "contact_id"))
    private List<String> tags = new ArrayList<>();

    private String linkedInUrl;

    private String notes;

    private LocalDateTime lastContactedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum ContactStatus { LEAD, PROSPECT, CUSTOMER, CHURNED, PARTNER }
}
