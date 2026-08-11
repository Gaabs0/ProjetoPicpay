package org.example.adapters.out.Db;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxJPARepository extends JpaRepository<OutboxEntity, UUID> {

    List<OutboxEntity> findByTopicAndProcessedFalseOrderByCreatedAtAsc(String topic, Limit limit);
}
