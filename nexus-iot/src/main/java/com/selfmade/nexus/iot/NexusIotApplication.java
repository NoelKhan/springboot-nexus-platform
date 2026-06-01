package com.selfmade.nexus.iot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class NexusIotApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexusIotApplication.class, args);
    }
}
