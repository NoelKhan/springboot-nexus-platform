package com.selfmade.nexus.ai.kafka;

import com.selfmade.nexus.ai.service.InsightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Consumes CRM deal stage change events and asynchronously generates AI next-action suggestions.
 *
 * <p>This decouples the CRM service from AI: the CRM just publishes an event and
 * returns immediately; the AI service processes it in its own time.
 *
 * <p>Uses manual acknowledgment (MANUAL_IMMEDIATE) so we only commit the offset
 * after the AI call succeeds. If the LLM call fails, the message is retried.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DealEventConsumer {

    private final InsightService insightService;

    @KafkaListener(
            topics = "nexus.deal.events",
            groupId = "nexus-ai-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onDealStageChanged(ConsumerRecord<String, Map<String, Object>> record,
                                   Acknowledgment ack) {
        try {
            Map<String, Object> event = record.value();
            String dealTitle = (String) event.get("dealTitle");
            String from = (String) event.get("previousStage");
            String to = (String) event.get("newStage");
            String ownerId = (String) event.get("ownerId");

            String suggestions = insightService.suggestDealNextActions(dealTitle, from, to);
            log.info("AI suggestions for deal '{}' ({} → {}): {}", dealTitle, from, to, suggestions);

            // TODO: publish suggestions back via nexus.ai.insights topic
            // → nexus-notify will deliver them to the owner via WebSocket

            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process deal event: {}", record.key(), e);
            // Do NOT acknowledge — message will be retried by Kafka
        }
    }
}
