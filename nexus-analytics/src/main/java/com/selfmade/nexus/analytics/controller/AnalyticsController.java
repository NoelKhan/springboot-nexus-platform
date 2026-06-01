package com.selfmade.nexus.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final JobLauncher jobLauncher;
    private final Job journalAnalyticsJob;

    /** Manually trigger the nightly batch job (ADMIN only) */
    @PostMapping("/batch/journal/trigger")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> triggerJournalBatch() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDate("date", LocalDate.now())
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncher.run(journalAnalyticsJob, params);
        return ResponseEntity.ok(Map.of(
                "jobId", execution.getJobId(),
                "status", execution.getStatus().name(),
                "startTime", execution.getStartTime() != null ? execution.getStartTime().toString() : "pending"
        ));
    }

    /** Journal mood trend for the current user */
    @GetMapping("/journal/mood-trend")
    public ResponseEntity<Map<String, Object>> moodTrend(
            Principal principal,
            @RequestParam(defaultValue = "30") int days) {
        // Query nexus_analytics journal_analytics table for this user
        return ResponseEntity.ok(Map.of(
                "userId", principal.getName(),
                "period", days + " days",
                "message", "Wire up JdbcTemplate query to journal_analytics table"
        ));
    }

    /** CRM pipeline summary */
    @GetMapping("/crm/pipeline")
    public ResponseEntity<Map<String, Object>> crmPipeline(Principal principal) {
        return ResponseEntity.ok(Map.of(
                "userId", principal.getName(),
                "message", "Wire up JdbcTemplate or JPA query to nexus_crm database"
        ));
    }
}
