package com.selfmade.nexus.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Nexus API Gateway.
 *
 * <p>Single entry point for all external traffic. Responsibilities:
 * <ul>
 *   <li>Route requests to the correct downstream microservice</li>
 *   <li>Validate JWT tokens before forwarding (global JwtGatewayFilter)</li>
 *   <li>Apply rate limiting per user/IP via Redis token bucket</li>
 *   <li>Circuit-break requests to unhealthy downstream services</li>
 *   <li>Propagate tracing headers (B3 / W3C traceparent)</li>
 * </ul>
 *
 * <p>Uses Spring Cloud Gateway (WebFlux-based, reactive) — NOT Spring MVC.
 * Do not add spring-boot-starter-web; it conflicts with spring-cloud-starter-gateway.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NexusGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusGatewayApplication.class, args);
    }
}
