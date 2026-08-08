package org.example.infra.adapter.out.notification;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.example.domain.model.Usuario;
import org.example.domain.port.out.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;



@Component
public class HttpNotificationAdapter extends NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(HttpNotificationAdapter.class);

    private static final String CB_INSTANCE_NAME = "notificationService";

    private final RestClient restClient;

    public HttpNotificationAdapter(@Qualifier("notificationRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @CircuitBreaker(name = CB_INSTANCE_NAME, fallbackMethod = "notifyFallback")
    @Retry(name = CB_INSTANCE_NAME)
    public void notify(Usuario payee, String message) {
        NotificationRequest body = new NotificationRequest(payee.getEmail(), message);

        log.info("Enviando notificação para payeeId={} email={}", payee.getId(), payee.getEmail());

        restClient.post()
                .uri("/api/v1/notify")
                .body(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new NotificationDeliveryException(
                            "Serviço de notificação retornou status " + response.getStatusCode());
                })
                .toBodilessEntity();

        log.info("Notificação enviada com sucesso para payeeId={}", payee.getId());
    }

    private void notifyFallback(Usuario payee, String message, Throwable ex) {
        log.warn("Falha ao notificar payeeId={} email={} após esgotar tentativas. " +
                        "A transferência NÃO será revertida — notificação é best-effort. Causa: {}",
                payee.getId(), payee.getEmail(), ex.getMessage());

        // Ponto de extensão: publicar evento para reprocessamento assíncrono.
        // Ex: notificationRetryQueuePublisher.publish(new FailedNotificationEvent(payee.getId(), message));
    }


    static class NotificationDeliveryException extends RuntimeException {
        NotificationDeliveryException(String message) {
            super(message);
        }
    }
}

