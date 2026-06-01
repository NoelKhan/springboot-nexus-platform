package com.selfmade.nexus.journal.service;

import com.selfmade.nexus.journal.document.JournalEntry;
import com.selfmade.nexus.journal.entity.Note;
import com.selfmade.nexus.journal.repository.JournalEntryRepository;
import com.selfmade.nexus.journal.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Journal service — demonstrates Spring Cache with Redis and multi-DB writes.
 *
 * <p>Cache strategy:
 * <ul>
 *   <li>{@code journal:user:<userId>:recent} — last 20 entries, evicted on any write</li>
 *   <li>{@code journal:entry:<id>} — individual entry, evicted on update/delete</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class JournalService {

    private final JournalEntryRepository journalRepo;
    private final NoteRepository noteRepo;

    // ─── Journal Entries (MongoDB) ───────────────────────────────────────────

    @Cacheable(value = "journal.recent", key = "#userId + ':' + #pageable.pageNumber")
    public Page<JournalEntry> listEntries(String userId, Pageable pageable) {
        return journalRepo.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Cacheable(value = "journal.entry", key = "#id")
    public JournalEntry getEntry(String id, String userId) {
        JournalEntry entry = journalRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entry not found"));
        if (!entry.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return entry;
    }

    @CacheEvict(value = "journal.recent", key = "#userId + ':0'")
    public JournalEntry createEntry(JournalEntry entry, String userId) {
        entry.setUserId(userId);
        return journalRepo.save(entry);
    }

    @CacheEvict(value = {"journal.recent", "journal.entry"}, allEntries = true)
    public JournalEntry updateEntry(String id, JournalEntry updates, String userId) {
        JournalEntry existing = getEntry(id, userId);
        existing.setTitle(updates.getTitle());
        existing.setContent(updates.getContent());
        existing.setTags(updates.getTags());
        existing.setMood(updates.getMood());
        return journalRepo.save(existing);
    }

    @CacheEvict(value = {"journal.recent", "journal.entry"}, allEntries = true)
    public void deleteEntry(String id, String userId) {
        JournalEntry entry = getEntry(id, userId);
        journalRepo.delete(entry);
    }

    public List<JournalEntry> getEntriesThisWeek(String userId) {
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7);
        return journalRepo.findByUserIdAndDateRange(userId, weekStart, LocalDateTime.now());
    }

    public boolean wroteToday(String userId) {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return journalRepo.existsByUserIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
    }

    // ─── Notes (PostgreSQL/JPA) ──────────────────────────────────────────────

    public List<Note> listNotes(String userId) {
        return noteRepo.findByUserIdAndStatusOrderByPinnedDescSortOrderAsc(
                userId, Note.NoteStatus.ACTIVE);
    }

    public Note getNote(UUID id, String userId) {
        Note note = noteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
        if (!note.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return note;
    }

    @Transactional  // JPA operations need @Transactional; MongoDB doesn't require it by default
    public Note createNote(Note note, String userId) {
        note.setUserId(userId);
        return noteRepo.save(note);
    }

    @Transactional
    public Note updateNote(UUID id, Note updates, String userId) {
        Note existing = getNote(id, userId);
        existing.setTitle(updates.getTitle());
        existing.setContent(updates.getContent());
        existing.setPinned(updates.isPinned());
        existing.setNotebookId(updates.getNotebookId());
        return noteRepo.save(existing);
    }

    @Transactional
    public void archiveNote(UUID id, String userId) {
        Note note = getNote(id, userId);
        note.setStatus(Note.NoteStatus.ARCHIVED);
        noteRepo.save(note);
    }
}
