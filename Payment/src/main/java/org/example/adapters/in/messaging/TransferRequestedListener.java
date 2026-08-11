package org.example.adapters.in.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.port.in.ProcessTransferUseCase;
import org.example.utils.Converter;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferRequestedListener {

    private final ProcessTransferUseCase processTransferUseCase;
    private final Converter converter;

    @KafkaListener(topics = "transfer_requests")
    public void onTransferRequested(String message) {

        var event = converter.readValue(message, TransferRequestedEvent.class);

        if (event.transferId() == null) {
            log.warn("Evento sem transfer_id, descartando: {}", message);
            return;
        }

        processTransferUseCase.process(event.transferId());
    }
}
