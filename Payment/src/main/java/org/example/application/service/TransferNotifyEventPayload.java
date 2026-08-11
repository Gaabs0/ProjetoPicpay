package org.example.application.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferNotifyEventPayload(
    @JsonProperty("event_id") UUID eventId,
    @JsonProperty("event_type") String eventType,
    @JsonProperty("timestamp") Instant timestamp,
    @JsonProperty("transfer_id") Long transferId,
    @JsonProperty("payer_id") Long payerId,
    @JsonProperty("payee_id") Long payeeId,
    @JsonProperty("value") BigDecimal value,
    @JsonProperty("status") String status
) {
}
