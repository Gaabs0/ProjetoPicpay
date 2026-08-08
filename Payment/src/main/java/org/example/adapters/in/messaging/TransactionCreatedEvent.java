package org.example.adapters.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TransactionCreatedEvent(
        @JsonProperty("transfer_id") UUID transferId,
        @JsonProperty("payer_id") String payerId,
        @JsonProperty("payee_id") String payeeId,
        @JsonProperty("value") BigDecimal value,
        @JsonProperty("timestamp") Instant timestamp

        ) {

}
