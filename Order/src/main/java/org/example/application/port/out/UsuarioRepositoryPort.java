package org.example.application.port.out;

import org.example.domain.Usuario;

public interface UsuarioRepositoryPort {
    Usuario save (Usuario domain);
    Boolean validEmail (String email);
    Boolean validCpf(String cpf);
}
