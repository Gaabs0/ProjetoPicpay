package org.example.application.port.out;

import java.math.BigDecimal;

public interface UsuarioRepositoryPort {

    boolean debit(Long id, BigDecimal value);

    void credit(Long id, BigDecimal value);
}
