package org.example.application.service;

import jakarta.transaction.Transactional;
import org.example.domain.model.Usuario;
import org.example.domain.port.out.NotificationPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class TransferService {
    private final NotificationPort notificationSenderPort;


    public TransferService(NotificationPort notificationSenderPort) {
        this.notificationSenderPort = notificationSenderPort;
    }

    @Transactional
    public void transfer(Usuario payer, Usuario payee, BigDecimal value) {

        payer.debito(value);
        payee.credito(value);
        String message = String.format(
                "Você recebeu uma transferência de R$ %.2f de %s",
                value, payer.getFullName());

        notificationSenderPort.notify(payee, message);
    }
}


