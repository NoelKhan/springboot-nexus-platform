package com.selfmade.nexus.crm.event;

/**
 * Kafka event published when a deal moves between pipeline stages.
 *
 * <p>Consumers:
 * <ul>
 *   <li>nexus-ai: trigger next-action suggestions via LLM</li>
 *   <li>nexus-notify: send congratulatory / follow-up email to deal owner</li>
 *   <li>nexus-analytics: update pipeline conversion metrics</li>
 * </ul>
 */
public record DealStageChangedEvent(
        String dealId,
        String dealTitle,
        String ownerId,
        String previousStage,
        String newStage
) {}
