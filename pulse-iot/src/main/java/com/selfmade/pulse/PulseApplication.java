package com.selfmade.pulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * PULSE — Reactive IoT Operations Platform.
 *
 * <p>This is a pure-reactive Spring WebFlux application.
 * Key distinction from NEXUS: NO spring-boot-starter-web here — only webflux.
 * Mixing both on the classpath will break the reactive auto-configuration.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class PulseApplication {
    public static void main(String[] args) {
        SpringApplication.run(PulseApplication.class, args);
    }
}
