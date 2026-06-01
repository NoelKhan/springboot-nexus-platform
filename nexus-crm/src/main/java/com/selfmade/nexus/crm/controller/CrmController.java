package com.selfmade.nexus.crm.controller;

import com.selfmade.nexus.crm.entity.Contact;
import com.selfmade.nexus.crm.entity.Deal;
import com.selfmade.nexus.crm.service.CrmService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/crm")
@RequiredArgsConstructor
public class CrmController {

    private final CrmService crmService;

    // ─── Contacts ────────────────────────────────────────────────────────────

    @GetMapping("/contacts")
    public List<Contact> listContacts(Principal principal) {
        return crmService.listContacts(principal.getName());
    }

    @GetMapping("/contacts/{id}")
    public Contact getContact(@PathVariable UUID id, Principal principal) {
        return crmService.getContact(id, principal.getName());
    }

    @PostMapping("/contacts")
    public ResponseEntity<Contact> createContact(
            @RequestBody Contact contact, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crmService.createContact(contact, principal.getName()));
    }

    @PutMapping("/contacts/{id}")
    public Contact updateContact(
            @PathVariable UUID id,
            @RequestBody Contact updates,
            Principal principal) {
        return crmService.updateContact(id, updates, principal.getName());
    }

    // ─── Deals ───────────────────────────────────────────────────────────────

    @GetMapping("/deals")
    public List<Deal> listDeals(Principal principal) {
        return crmService.listDeals(principal.getName());
    }

    @PostMapping("/deals")
    public ResponseEntity<Deal> createDeal(
            @RequestBody Deal deal, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crmService.createDeal(deal, principal.getName()));
    }

    @PatchMapping("/deals/{id}/stage")
    public Deal moveDealStage(
            @PathVariable UUID id,
            @RequestParam Deal.DealStage stage,
            Principal principal) {
        return crmService.moveDealStage(id, stage, principal.getName());
    }
}
