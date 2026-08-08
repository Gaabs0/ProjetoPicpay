package org.example.application.port.in;

import java.math.BigDecimal;

public interface TransferenciaUseCase {

    Long transfer(Long payer, Long payee, BigDecimal value);
}
