package com.selfmade.nexus.journal.controller;

import com.selfmade.nexus.journal.document.JournalEntry;
import com.selfmade.nexus.journal.entity.Note;
import com.selfmade.nexus.journal.service.JournalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/journal")
@RequiredArgsConstructor
public class JournalController {

    private final JournalService journalService;

    // ─── Journal Entries ─────────────────────────────────────────────────────

    @GetMapping("/entries")
    public Page<JournalEntry> listEntries(
            Principal principal,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return journalService.listEntries(principal.getName(), pageable);
    }

    @GetMapping("/entries/{id}")
    public JournalEntry getEntry(@PathVariable String id, Principal principal) {
        return journalService.getEntry(id, principal.getName());
    }

    @PostMapping("/entries")
    public ResponseEntity<JournalEntry> createEntry(
            @RequestBody JournalEntry entry, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(journalService.createEntry(entry, principal.getName()));
    }

    @PutMapping("/entries/{id}")
    public JournalEntry updateEntry(
            @PathVariable String id,
            @RequestBody JournalEntry updates,
            Principal principal) {
        return journalService.updateEntry(id, updates, principal.getName());
    }

    @DeleteMapping("/entries/{id}")
    public ResponseEntity<Void> deleteEntry(@PathVariable String id, Principal principal) {
        journalService.deleteEntry(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/entries/week")
    public List<JournalEntry> thisWeek(Principal principal) {
        return journalService.getEntriesThisWeek(principal.getName());
    }

    @GetMapping("/streak/today")
    public ResponseEntity<Boolean> wroteToday(Principal principal) {
        return ResponseEntity.ok(journalService.wroteToday(principal.getName()));
    }

    // ─── Notes ───────────────────────────────────────────────────────────────

    @GetMapping("/notes")
    public List<Note> listNotes(Principal principal) {
        return journalService.listNotes(principal.getName());
    }

    @GetMapping("/notes/{id}")
    public Note getNote(@PathVariable UUID id, Principal principal) {
        return journalService.getNote(id, principal.getName());
    }

    @PostMapping("/notes")
    public ResponseEntity<Note> createNote(
            @Valid @RequestBody Note note, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(journalService.createNote(note, principal.getName()));
    }

    @PutMapping("/notes/{id}")
    public Note updateNote(
            @PathVariable UUID id,
            @RequestBody Note updates,
            Principal principal) {
        return journalService.updateNote(id, updates, principal.getName());
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<Void> archiveNote(@PathVariable UUID id, Principal principal) {
        journalService.archiveNote(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
