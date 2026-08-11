package org.example.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.port.in.NotifyTransferUseCase;
import org.example.application.port.out.NotificationPort;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.Transferencia;
import org.example.domain.TransferenciaStatus;
import org.example.domain.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotifyTransferService implements NotifyTransferUseCase {

    private final TransferenciaRepositoryPort transferenciaRepository;
    private final UsuarioRepositoryPort usuarioRepository;
    private final NotificationPort notificationPort;

    @Override
    @Transactional
    public void notifyTransfer(Transferencia transferencia) {

        if (!transferenciaRepository.markNotified(transferencia.getId())) {
            log.info("Transferência {} já notificada; ignorando", transferencia.getId());
            return;
        }

        var pagador = usuarioRepository.findById(transferencia.getPayerId())
            .orElseThrow(() -> new IllegalStateException("Pagador não encontrado: " + transferencia.getPayerId()));

        var recebedor = usuarioRepository.findById(transferencia.getPayeeId())
            .orElseThrow(() -> new IllegalStateException("Recebedor não encontrado: " + transferencia.getPayeeId()));

        notifyPagador(pagador, recebedor, transferencia);

        if (transferencia.getStatus() == TransferenciaStatus.APPROVED)
            notifyRecebedor(pagador, recebedor, transferencia);
    }

    private void notifyPagador(Usuario pagador, Usuario recebedor, Transferencia transferencia) {

        var resultado = transferencia.getStatus() == TransferenciaStatus.APPROVED ? "APROVADA" : "NEGADA";

        notificationPort.notify(pagador.getEmail(), String.format(
            "Transferência de R$%s %s para %s",
            formatValor(transferencia.getValor()), resultado, recebedor.getEmail()));
    }

    private void notifyRecebedor(Usuario pagador, Usuario recebedor, Transferencia transferencia) {

        notificationPort.notify(recebedor.getEmail(), String.format(
            "Você recebeu uma transferência de R$%s de %s",
            formatValor(transferencia.getValor()), pagador.getEmail()));
    }

    private String formatValor(BigDecimal valor) {
        return valor.setScale(2).toPlainString();
    }
}
