package org.example.adapters.out.Db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.domain.TransferenciaStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@Builder
@Table(name = "tb_transfer")
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payer_id", nullable = false)
    private Long payerId;

    @Column(name = "payee_id", nullable = false)
    private Long payeeId;

    @Column(precision = 19, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private TransferenciaStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
