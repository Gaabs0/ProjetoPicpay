package org.example.domain;

import java.time.Instant;
import java.util.UUID;

public record OutboxEvent(
    UUID eventId,
    String eventType,
    String topic,
    String payload,
    Instant createdAt,
    boolean processed
) {

    public static OutboxEvent pending(String eventType, String topic, String payload) {
        return new OutboxEvent(UUID.randomUUID(), eventType, topic, payload, Instant.now(), false);
    }
}
