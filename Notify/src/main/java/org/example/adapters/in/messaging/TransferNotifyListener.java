package org.example.adapters.in.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.port.in.NotifyTransferUseCase;
import org.example.domain.Transferencia;
import org.example.domain.TransferenciaStatus;
import org.example.utils.Converter;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferNotifyListener {

    private final NotifyTransferUseCase notifyTransferUseCase;
    private final Converter converter;

    @KafkaListener(topics = "transfer-notify")
    public void onTransferNotify(String message) {

        var event = converter.readValue(message, TransferNotifyEvent.class);

        if (event.transferId() == null || event.status() == null) {
            log.warn("Evento sem transfer_id ou status, descartando: {}", message);
            return;
        }

        notifyTransferUseCase.notifyTransfer(Transferencia.builder()
            .id(event.transferId())
            .payerId(event.payerId())
            .payeeId(event.payeeId())
            .valor(event.value())
            .status(TransferenciaStatus.valueOf(event.status()))
            .build());
    }
}
