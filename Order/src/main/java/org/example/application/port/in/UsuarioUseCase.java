package org.example.application.port.in;

import org.example.domain.Usuario;

public interface UsuarioUseCase {

    Usuario createuser(Usuario domain);
    void AddBalance(Long id, Double balance);
}
