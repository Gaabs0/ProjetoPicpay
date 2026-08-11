package org.example.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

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
}
