package com.selfmade.nexus.ai.controller;

import com.selfmade.nexus.ai.service.InsightService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final InsightService insightService;

    /** Get an AI insight for a specific journal entry */
    @PostMapping("/insights/journal/{entryId}")
    public ResponseEntity<String> journalInsight(
            @PathVariable String entryId,
            @RequestBody String content,
            Principal principal) {
        return ResponseEntity.ok(
                insightService.generateJournalInsight(entryId, content, principal.getName()));
    }

    /** Summarise a batch of journal entries (weekly/monthly digest) */
    @PostMapping("/summarise")
    public ResponseEntity<String> summarise(
            @RequestBody List<String> entries,
            @RequestParam(defaultValue = "weekly") String period,
            Principal principal) {
        return ResponseEntity.ok(
                insightService.summariseEntries(entries, principal.getName(), period));
    }

    /** Semantic search across journal entries using vector similarity */
    @GetMapping("/search")
    public ResponseEntity<List<String>> semanticSearch(
            @RequestParam String q,
            @RequestParam(defaultValue = "5") int limit,
            Principal principal) {
        return ResponseEntity.ok(
                insightService.semanticSearch(q, principal.getName(), limit));
    }
}
