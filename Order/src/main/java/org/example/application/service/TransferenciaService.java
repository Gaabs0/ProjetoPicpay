package org.example.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.example.application.port.in.TransferenciaUseCase;
import org.example.application.port.out.OutboxRepositoryPort;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.OutboxEvent;
import org.example.domain.Transferencia;
import org.example.domain.Usuario;
import org.example.domain.UsuarioTipo;
import org.example.utils.Converter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferenciaService implements TransferenciaUseCase {

    private static final String TRANSFERS_TOPIC = "transfer_requests";
    private static final String EVENT_TYPE = "TRANSFER_PENDING";

    private final UsuarioRepositoryPort usuarioRepository;
    private final TransferenciaRepositoryPort transferenciaRepository;
    private final OutboxRepositoryPort outboxRepository;
    private final Converter converter;

    @Override
    @Transactional
    public Long transfer(Long payer, Long payee, BigDecimal value) {

        validate(payer, payee, value);

        var pagador = usuarioRepository.findById(payer)
            .orElseThrow(() -> new IllegalArgumentException("Pagador não encontrado."));

        usuarioRepository.findById(payee)
            .orElseThrow(() -> new IllegalArgumentException("Recebedor não encontrado."));

        validatePagador(pagador, value);

        var transferencia = transferenciaRepository.save(Transferencia.pending(payer, payee, value));

        var event = OutboxEvent.pending(EVENT_TYPE, TRANSFERS_TOPIC, serializePayload(transferencia));
        outboxRepository.save(event);

        return transferencia.getId();
    }

    private void validate(Long payer, Long payee, BigDecimal value) {

        if (payer == null || payee == null)
            throw new IllegalArgumentException("Pagador e recebedor são obrigatórios.");

        if (payer.equals(payee))
            throw new IllegalArgumentException("Pagador e recebedor não podem ser o mesmo usuário.");

        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("O valor da transferência deve ser maior que zero.");

        if (value.scale() > 2)
            throw new IllegalArgumentException("O valor da transferência não pode ter mais de duas casas decimais.");
    }

    private void validatePagador(Usuario pagador, BigDecimal value) {

        if (pagador.getTipo() == UsuarioTipo.LOJISTA)
            throw new IllegalArgumentException("Lojistas não podem enviar dinheiro, apenas receber.");

        if (pagador.getSaldo().compareTo(value) < 0)
            throw new IllegalArgumentException("Saldo insuficiente.");
    }

    private String serializePayload(Transferencia transferencia) {

        var payload = new TransferPendingEventPayload(
            UUID.randomUUID(), EVENT_TYPE, Instant.now(), transferencia.getId(),
            transferencia.getPayerId(), transferencia.getPayeeId(), transferencia.getValor());

        try {
            return converter.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                "Falha ao serializar o evento " + EVENT_TYPE + " da transferência " + transferencia.getId(), e);
        }
    }
}
