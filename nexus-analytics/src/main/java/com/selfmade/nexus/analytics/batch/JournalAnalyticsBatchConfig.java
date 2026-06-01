package com.selfmade.nexus.analytics.batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.MongoItemReader;
import org.springframework.batch.item.data.builder.MongoItemReaderBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.Map;

/**
 * Spring Batch 5 nightly analytics job.
 *
 * <p>Architecture of a batch job:
 * <pre>
 * JOB
 * └── STEP: journal-analytics-step
 *     ├── READER:    MongoItemReader (reads journal entries from MongoDB)
 *     ├── PROCESSOR: Calculates mood score and word count per entry
 *     └── WRITER:    JdbcBatchItemWriter (bulk-inserts analytics to PostgreSQL)
 * </pre>
 *
 * <p>Spring Batch handles:
 * <ul>
 *   <li>Checkpointing — if the job fails midway, it restarts from the last checkpoint</li>
 *   <li>Retry/skip — configurable per step</li>
 *   <li>Job metadata — stored in {@code nexus_batch} PostgreSQL database</li>
 *   <li>JobExplorer/JobOperator — query job history via REST API</li>
 * </ul>
 */
@Configuration
@Slf4j
public class JournalAnalyticsBatchConfig {

    /** Runs at 2:00 AM every night. Cron: second minute hour day month weekday */
    @Scheduled(cron = "0 0 2 * * *")
    public void triggerNightlyJob() {
        log.info("Nightly journal analytics job triggered for {}", LocalDate.now());
        // In production, use JobLauncher to trigger the job
        // jobLauncher.run(journalAnalyticsJob, new JobParametersBuilder()
        //     .addLocalDate("date", LocalDate.now())
        //     .toJobParameters());
    }

    @Bean
    public Job journalAnalyticsJob(JobRepository jobRepository, Step journalAnalyticsStep) {
        return new JobBuilder("journal-analytics-job", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(journalAnalyticsStep)
                .build();
    }

    @Bean
    public Step journalAnalyticsStep(
            JobRepository jobRepository,
            PlatformTransactionManager txManager,
            ItemReader<Map<String, Object>> journalReader,
            ItemProcessor<Map<String, Object>, AnalyticsRecord> moodProcessor,
            ItemWriter<AnalyticsRecord> analyticsWriter) {

        return new StepBuilder("journal-analytics-step", jobRepository)
                .<Map<String, Object>, AnalyticsRecord>chunk(100, txManager) // process 100 at a time
                .reader(journalReader)
                .processor(moodProcessor)
                .writer(analyticsWriter)
                .faultTolerant()
                .retryLimit(3)
                .retry(Exception.class)
                .build();
    }

    @Bean
    public MongoItemReader<Map<String, Object>> journalReader(MongoTemplate mongoTemplate) {
        return new MongoItemReaderBuilder<Map<String, Object>>()
                .name("journal-reader")
                .template(mongoTemplate)
                .collection("journal_entries")
                .jsonQuery("{}")
                .targetType((Class<Map<String, Object>>) (Class<?>) Map.class)
                .sorts(Map.of("createdAt", Sort.Direction.ASC))
                .pageSize(100)
                .build();
    }

    @Bean
    public ItemProcessor<Map<String, Object>, AnalyticsRecord> moodProcessor() {
        return item -> {
            String mood = (String) item.getOrDefault("mood", "NEUTRAL");
            String content = (String) item.getOrDefault("content", "");
            int wordCount = content.isBlank() ? 0 : content.split("\\s+").length;
            double moodScore = switch (mood) {
                case "GREAT"      -> 1.0;
                case "GOOD"       -> 0.75;
                case "EXCITED"    -> 0.9;
                case "REFLECTIVE" -> 0.5;
                case "LOW"        -> 0.25;
                case "ANXIOUS"    -> 0.2;
                default           -> 0.5;
            };
            return new AnalyticsRecord(
                    (String) item.get("userId"),
                    mood,
                    moodScore,
                    wordCount,
                    (String) item.get("createdAt")
            );
        };
    }

    @Bean
    public JdbcBatchItemWriter<AnalyticsRecord> analyticsWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<AnalyticsRecord>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO journal_analytics (user_id, mood, mood_score, word_count, entry_date)
                        VALUES (:userId, :mood, :moodScore, :wordCount, :entryDate::date)
                        ON CONFLICT (user_id, entry_date) DO UPDATE
                        SET mood = EXCLUDED.mood, mood_score = EXCLUDED.mood_score
                        """)
                .beanMapped()
                .build();
    }

    public record AnalyticsRecord(
            String userId,
            String mood,
            double moodScore,
            int wordCount,
            String entryDate
    ) {}
}
