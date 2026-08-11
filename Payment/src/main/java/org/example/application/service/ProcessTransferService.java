package org.example.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.port.in.ProcessTransferUseCase;
import org.example.application.port.out.AuthorizerPort;
import org.example.application.port.out.OutboxRepositoryPort;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.OutboxEvent;
import org.example.domain.Transferencia;
import org.example.domain.TransferenciaStatus;
import org.example.utils.Converter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessTransferService implements ProcessTransferUseCase {

    private static final String NOTIFY_TOPIC = "transfer-notify";
    private static final String EVENT_TYPE_APPROVED = "TRANSFER_APPROVED";
    private static final String EVENT_TYPE_DECLINED = "TRANSFER_DECLINED";

    private final TransferenciaRepositoryPort transferenciaRepository;
    private final UsuarioRepositoryPort usuarioRepository;
    private final OutboxRepositoryPort outboxRepository;
    private final AuthorizerPort authorizer;
    private final Converter converter;

    @Override
    @Transactional
    public void process(Long transferId) {

        var transferencia = transferenciaRepository.lockById(transferId)
            .orElseThrow(() -> new IllegalStateException("Transferência não encontrada: " + transferId));

        if (transferencia.getStatus() != TransferenciaStatus.PENDING) {
            log.info("Transferência {} já processada com status {}; ignorando",
                transferId, transferencia.getStatus());
            return;
        }

        if (!authorizer.authorize()) {
            decline(transferencia, "não autorizada pelo serviço autorizador");
            return;
        }

        if (!usuarioRepository.debit(transferencia.getPayerId(), transferencia.getValor())) {
            decline(transferencia, "saldo insuficiente do pagador " + transferencia.getPayerId());
            return;
        }

        usuarioRepository.credit(transferencia.getPayeeId(), transferencia.getValor());

        finish(transferencia, TransferenciaStatus.APPROVED, EVENT_TYPE_APPROVED);
        log.info("Transferência {} aprovada", transferId);
    }

    private void decline(Transferencia transferencia, String motivo) {
        log.info("Transferência {} recusada: {}", transferencia.getId(), motivo);
        finish(transferencia, TransferenciaStatus.DECLINED, EVENT_TYPE_DECLINED);
    }

    private void finish(Transferencia transferencia, TransferenciaStatus status, String eventType) {

        transferenciaRepository.updateStatus(transferencia.getId(), status);
        transferencia.setStatus(status);

        outboxRepository.save(
            OutboxEvent.pending(eventType, NOTIFY_TOPIC, serializePayload(transferencia, eventType)));
    }

    private String serializePayload(Transferencia transferencia, String eventType) {

        var payload = new TransferNotifyEventPayload(
            UUID.randomUUID(), eventType, Instant.now(), transferencia.getId(),
            transferencia.getPayerId(), transferencia.getPayeeId(), transferencia.getValor(),
            transferencia.getStatus().name());

        try {
            return converter.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                "Falha ao serializar o evento " + eventType + " da transferência " + transferencia.getId(), e);
        }
    }
}
