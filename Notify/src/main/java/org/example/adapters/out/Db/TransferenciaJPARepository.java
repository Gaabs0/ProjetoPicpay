package org.example.adapters.out.Db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferenciaJPARepository extends JpaRepository<TransferenciaEntity, Long> {

    @Modifying
    @Query("update TransferenciaEntity t set t.notified = true where t.id = :id and t.notified = false")
    int markNotified(@Param("id") Long id);
}
