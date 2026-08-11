package org.example.adapters.out.Db;

import jakarta.persistence.LockModeType;
import org.example.domain.TransferenciaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransferenciaJPARepository extends JpaRepository<TransferenciaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TransferenciaEntity t where t.id = :id")
    Optional<TransferenciaEntity> lockById(@Param("id") Long id);

    @Modifying
    @Query("update TransferenciaEntity t set t.status = :status where t.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") TransferenciaStatus status);
}
