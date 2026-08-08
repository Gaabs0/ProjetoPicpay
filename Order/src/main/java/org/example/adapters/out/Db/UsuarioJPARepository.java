package org.example.adapters.out.Db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface UsuarioJPARepository extends JpaRepository<UsuarioEntity, Long > {

    Boolean existsByEmail(String email);
    Boolean existsByCpf(String cpf);

    @Modifying
    @Query("update UsuarioEntity u set u.saldo = u.saldo + :valor where u.id = :id")
    int addBalance(@Param("id") Long id, @Param("valor") BigDecimal valor);
}
