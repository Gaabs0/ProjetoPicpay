package org.example.application.port.out;

import org.example.domain.Usuario;

import java.math.BigDecimal;

public interface UsuarioRepositoryPort {
    Usuario save (Usuario domain);
    Boolean validEmail (String email);
    Boolean validCpf(String cpf);
    void addBalance(Long id, BigDecimal balance);
}
