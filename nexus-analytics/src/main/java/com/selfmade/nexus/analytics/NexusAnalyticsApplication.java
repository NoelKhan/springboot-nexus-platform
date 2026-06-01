package com.selfmade.nexus.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling  // activates @Scheduled methods for nightly batch triggers
public class NexusAnalyticsApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexusAnalyticsApplication.class, args);
    }
}
