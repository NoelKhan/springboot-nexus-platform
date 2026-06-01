package com.selfmade.nexus.notify.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Spring WebSocket + STOMP configuration.
 *
 * <p>Architecture:
 * <pre>
 * Browser ──STOMP over WS──► /ws endpoint ──► message broker ──► /topic/... (broadcast)
 *                                                               └──► /queue/... (user-specific)
 * </pre>
 *
 * <p>The in-memory broker is used here. For production with multiple instances,
 * replace with a full STOMP broker relay (RabbitMQ or ActiveMQ):
 * {@code registry.enableStompBrokerRelay("/topic", "/queue").setRelayHost("rabbitmq");}
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Enable simple in-memory broker for /topic (broadcast) and /queue (user-specific)
        registry.enableSimpleBroker("/topic", "/queue");

        // Client messages sent to /app/... are routed to @MessageMapping methods
        registry.setApplicationDestinationPrefixes("/app");

        // User-specific queues: /user/{username}/queue/notifications
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")  // restrict in production
                .withSockJS();  // SockJS fallback for browsers without WebSocket
    }
}
