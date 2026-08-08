package org.example.adapters.out.Db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferenciaJPARepository extends JpaRepository<TransferenciaEntity, Long> {
}
