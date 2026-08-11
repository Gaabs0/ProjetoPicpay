package org.example.application.port.out;

import org.example.domain.Usuario;

import java.util.Optional;

public interface UsuarioRepositoryPort {

    Optional<Usuario> findById(Long id);
}
