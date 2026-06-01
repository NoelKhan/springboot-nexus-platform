package com.selfmade.nexus.registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Service Registry.
 *
 * <p>All Nexus microservices register with this server on startup.
 * The Gateway uses it to discover service instances for load-balanced routing.
 *
 * <p>Dashboard available at: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class NexusRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusRegistryApplication.class, args);
    }
}
