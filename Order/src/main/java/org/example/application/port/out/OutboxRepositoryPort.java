package org.example.application.port.out;

import org.example.domain.OutboxEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxRepositoryPort {

    OutboxEvent save(OutboxEvent event);

    List<OutboxEvent> findUnprocessedBatch(String topic, int limit);

    void markProcessed(UUID eventId);
}
