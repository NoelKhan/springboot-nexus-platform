package com.selfmade.nexus.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Rate-limit by client address. The gateway's default key is the signed-in principal, which
 * is empty for sign-up and login, and the limiter rejects requests with an empty key.
 */
@Configuration
public class RateLimitConfig {

    @Bean
    public KeyResolver clientAddressKeyResolver() {
        return exchange -> Mono.justOrEmpty(exchange.getRequest().getRemoteAddress())
                .map(address -> address.getAddress().getHostAddress())
                .defaultIfEmpty("unknown");
    }
}
