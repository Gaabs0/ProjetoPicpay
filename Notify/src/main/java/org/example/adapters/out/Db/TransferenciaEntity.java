package org.example.adapters.out.Db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_transfer")
@Getter
@Setter
@NoArgsConstructor
public class TransferenciaEntity {

    @Id
    private Long id;

    @Column(name = "notified", nullable = false)
    private boolean notified;
}
