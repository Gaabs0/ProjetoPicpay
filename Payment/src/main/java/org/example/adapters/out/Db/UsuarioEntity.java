package org.example.adapters.out.Db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_user")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioEntity {

    @Id
    private Long id;

    @Column(precision = 19, scale = 2)
    private BigDecimal saldo;
}
