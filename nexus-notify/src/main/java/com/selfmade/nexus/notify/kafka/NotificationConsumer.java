package com.selfmade.nexus.notify.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Kafka consumer that bridges events from other services into WebSocket notifications.
 *
 * <p>Any service can publish to {@code nexus.notifications} to trigger:
 * <ul>
 *   <li>A real-time WebSocket push to the target user's browser</li>
 *   <li>An email via {@link com.selfmade.nexus.notify.service.EmailService}</li>
 * </ul>
 *
 * <p>Expected message format:
 * <pre>
 * {
 *   "userId": "alice",
 *   "type": "DEAL_MOVED|AI_INSIGHT|IOT_ALERT|JOURNAL_REMINDER",
 *   "title": "Deal moved to Closed Won",
 *   "body": "Congratulations! BigCorp deal has been won.",
 *   "channel": "PUSH|EMAIL|BOTH"
 * }
 * </pre>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "nexus.notifications", groupId = "nexus-notify-group")
    public void onNotification(Map<String, Object> event) {
        String userId = (String) event.get("userId");
        String type = (String) event.get("type");
        String title = (String) event.get("title");
        String body = (String) event.get("body");
        String channel = (String) event.getOrDefault("channel", "PUSH");

        log.debug("Delivering {} notification to user={}: {}", type, userId, title);

        if ("PUSH".equals(channel) || "BOTH".equals(channel)) {
            // Deliver to /user/{userId}/queue/notifications
            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/notifications",
                    Map.of("type", type, "title", title, "body", body)
            );
        }

        // Email delivery handled by EmailService (subscribe to EMAIL or BOTH channel)
    }
}
