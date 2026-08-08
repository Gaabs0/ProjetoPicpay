package org.example.adapters.out.Db;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioJPARepository extends JpaRepository<UsuarioEntity, Long > {

    Boolean existsByEmail(String email);
    Boolean existsByCpf(String cpf);
}
