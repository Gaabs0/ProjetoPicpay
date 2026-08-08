package org.example.adapters.in.messaging;


import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionCreatedListener {

    private final ProcessPaymentUseCase processPaymentUseCase;

    @KafkaListener(topics = "transfer-requests", groupId = "payment-service")
    public void onOrderCreated(TransactionCreatedEvent event) {
        processPaymentUseCase.processPayment(
            new ProcessPaymentUseCase.ProcessPaymentCommand(event.orderId(), event.tenantId(), event.totalAmount()));
    }
}
