package org.example.application.port.out;

import org.example.domain.Usuario;

import java.math.BigDecimal;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Usuario save (Usuario domain);
    Boolean validEmail (String email);
    Boolean validCpf(String cpf);
    void addBalance(Long id, BigDecimal balance);
    Optional<Usuario> findById(Long id);
}
