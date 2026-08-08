package org.example.application.port.in;

import org.example.domain.Usuario;

import java.math.BigDecimal;

public interface UsuarioUseCase {

    Usuario createuser(Usuario domain);
    void AddBalance(Long id, BigDecimal balance);
}
