package com.selfmade.nexus.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Spring Cloud Config Server.
 *
 * <p>Serves configuration properties to all Nexus microservices from a centralised
 * location. In production, back this with a Git repository (spring.cloud.config.server.git.uri).
 * For local development, native filesystem profiles are used.
 *
 * <p>All other services must declare spring.config.import=configserver:http://localhost:8888
 */
@SpringBootApplication
@EnableConfigServer
public class NexusConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusConfigServerApplication.class, args);
    }
}
