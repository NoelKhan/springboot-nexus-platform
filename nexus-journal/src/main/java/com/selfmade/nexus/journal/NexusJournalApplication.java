package com.selfmade.nexus.journal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Nexus Journal Service.
 *
 * <p>Multiple Spring Data modules co-exist in the same service:
 * <ul>
 *   <li>Spring Data JPA → PostgreSQL (Notes, Notebooks)</li>
 *   <li>Spring Data MongoDB → journal entries (rich, flexible documents)</li>
 *   <li>Spring Data Elasticsearch → full-text search index</li>
 *   <li>Spring Data Redis → cache via @Cacheable</li>
 * </ul>
 *
 * <p>Spring Boot auto-configures all four data sources from application.yml.
 * Repository implementations are auto-detected and separated by package:
 * {@code repository.*} → Spring auto-detects the correct store from the interface supertype.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableJpaAuditing
@EnableMongoAuditing
public class NexusJournalApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusJournalApplication.class, args);
    }
}
