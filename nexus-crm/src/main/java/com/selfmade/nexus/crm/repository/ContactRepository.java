package com.selfmade.nexus.crm.repository;

import com.selfmade.nexus.crm.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contact, UUID> {
    List<Contact> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<Contact> findByOwnerIdAndStatus(String ownerId, Contact.ContactStatus status);
}
