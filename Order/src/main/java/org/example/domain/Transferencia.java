package org.example.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transferencia {
    private Long id;
    private Long payerId;
    private Long payeeId;
    private BigDecimal valor;
    private TransferenciaStatus status;
    private Instant createdAt;

    public static Transferencia pending(Long payerId, Long payeeId, BigDecimal valor) {
        return Transferencia.builder()
                .payerId(payerId)
                .payeeId(payeeId)
                .valor(valor)
                .status(TransferenciaStatus.PENDING)
                .createdAt(Instant.now())
                .build();
    }
}
