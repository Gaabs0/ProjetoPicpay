package org.example.adapters.out.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.port.out.OutboxRepositoryPort;
import org.example.domain.OutboxEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@SuppressWarnings({"unchecked", "rawtypes"})
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private static final int BATCH_SIZE = 100;
    private static final String TOPIC = "transfer_requests";

    private final OutboxRepositoryPort outboxRepositoryPort;
    private final KafkaTemplate kafkaTemplate;

    @Scheduled(fixedDelayString = "${outbox.relay.fixed-delay-ms:500}")
    public void relayPendingEvents() {
        for (OutboxEvent event : outboxRepositoryPort.findUnprocessedBatch(TOPIC, BATCH_SIZE)) {
            publish(event);
        }
    }

    private void publish(OutboxEvent event) {
        try {
            kafkaTemplate.send(event.topic(), event.eventId().toString(), event.payload()).get();
            outboxRepositoryPort.markProcessed(event.eventId());
        } catch (Exception e) {
            log.warn("Failed to publish outbox event {} to topic {}; will retry on next relay run",
                event.eventId(), event.topic(), e);
        }
    }
}
