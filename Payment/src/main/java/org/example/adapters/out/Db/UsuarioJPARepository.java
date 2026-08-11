package org.example.adapters.out.Db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface UsuarioJPARepository extends JpaRepository<UsuarioEntity, Long> {

    @Modifying
    @Query("update UsuarioEntity u set u.saldo = u.saldo - :valor where u.id = :id and u.saldo >= :valor")
    int debit(@Param("id") Long id, @Param("valor") BigDecimal valor);

    @Modifying
    @Query("update UsuarioEntity u set u.saldo = u.saldo + :valor where u.id = :id")
    int credit(@Param("id") Long id, @Param("valor") BigDecimal valor);
}
