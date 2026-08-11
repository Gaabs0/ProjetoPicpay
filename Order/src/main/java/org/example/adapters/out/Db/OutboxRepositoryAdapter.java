package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.OutboxRepositoryPort;
import org.example.domain.OutboxEvent;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxRepositoryAdapter implements OutboxRepositoryPort {

    private final OutboxJPARepository jpaRepository;

    @Override
    public OutboxEvent save(OutboxEvent event) {
        var entity = new OutboxEntity(event.eventId(), event.eventType(), event.topic(),
            event.payload(), event.createdAt(), event.processed());
        jpaRepository.save(entity);
        return event;
    }

    @Override
    public List<OutboxEvent> findUnprocessedBatch(String topic, int limit) {
        return jpaRepository.findByTopicAndProcessedFalseOrderByCreatedAtAsc(topic, Limit.of(limit)).stream()
            .map(entity -> new OutboxEvent(entity.getEventId(), entity.getEventType(), entity.getTopic(),
                entity.getPayload(), entity.getCreatedAt(), entity.isProcessed()))
            .toList();
    }

    @Override
    public void markProcessed(UUID eventId) {
        jpaRepository.findById(eventId).ifPresent(entity -> {
            entity.setProcessed(true);
            jpaRepository.save(entity);
        });
    }
}
