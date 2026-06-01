package com.selfmade.nexus.notify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableDiscoveryClient
@EnableAsync  // enables @Async on EmailService
public class NexusNotifyApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexusNotifyApplication.class, args);
    }
}
