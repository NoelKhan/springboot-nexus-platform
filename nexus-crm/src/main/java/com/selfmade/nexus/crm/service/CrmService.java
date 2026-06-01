package com.selfmade.nexus.crm.service;

import com.selfmade.nexus.crm.entity.Contact;
import com.selfmade.nexus.crm.entity.Deal;
import com.selfmade.nexus.crm.event.DealStageChangedEvent;
import com.selfmade.nexus.crm.repository.ContactRepository;
import com.selfmade.nexus.crm.repository.DealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CrmService {

    private final ContactRepository contactRepo;
    private final DealRepository dealRepo;
    private final KafkaTemplate<String, DealStageChangedEvent> kafkaTemplate;

    // ─── Contacts ────────────────────────────────────────────────────────────

    @Cacheable(value = "crm.contacts", key = "#ownerId")
    public List<Contact> listContacts(String ownerId) {
        return contactRepo.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    public Contact getContact(UUID id, String ownerId) {
        Contact contact = contactRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));
        if (!contact.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return contact;
    }

    @CacheEvict(value = "crm.contacts", key = "#ownerId")
    @Transactional
    public Contact createContact(Contact contact, String ownerId) {
        contact.setOwnerId(ownerId);
        return contactRepo.save(contact);
    }

    @CacheEvict(value = "crm.contacts", allEntries = true)
    @Transactional
    public Contact updateContact(UUID id, Contact updates, String ownerId) {
        Contact existing = getContact(id, ownerId);
        existing.setFirstName(updates.getFirstName());
        existing.setLastName(updates.getLastName());
        existing.setEmail(updates.getEmail());
        existing.setPhone(updates.getPhone());
        existing.setCompany(updates.getCompany());
        existing.setJobTitle(updates.getJobTitle());
        existing.setStatus(updates.getStatus());
        existing.setNotes(updates.getNotes());
        return contactRepo.save(existing);
    }

    // ─── Deals ───────────────────────────────────────────────────────────────

    public List<Deal> listDeals(String ownerId) {
        return dealRepo.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    @Transactional
    public Deal createDeal(Deal deal, String ownerId) {
        deal.setOwnerId(ownerId);
        return dealRepo.save(deal);
    }

    /**
     * Move a deal to a new pipeline stage.
     *
     * <p>After updating, publishes a {@link DealStageChangedEvent} to Kafka.
     * This allows the AI service to suggest next actions and the notification
     * service to alert the deal owner — without direct service coupling.
     */
    @Transactional
    public Deal moveDealStage(UUID dealId, Deal.DealStage newStage, String ownerId) {
        Deal deal = dealRepo.findById(dealId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Deal not found"));
        if (!deal.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Deal.DealStage previousStage = deal.getStage();
        deal.setStage(newStage);
        deal = dealRepo.save(deal);

        // Publish event — Kafka producer is async, does not block the HTTP response
        kafkaTemplate.send("nexus.deal.events",
                deal.getId().toString(),
                new DealStageChangedEvent(
                        deal.getId().toString(),
                        deal.getTitle(),
                        ownerId,
                        previousStage.name(),
                        newStage.name()
                ));

        return deal;
    }
}
