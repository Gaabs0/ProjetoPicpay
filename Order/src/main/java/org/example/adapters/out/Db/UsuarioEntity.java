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
import org.example.domain.UsuarioTipo;

import java.math.BigDecimal;
@Entity
@Data
@Builder
@Table(name = "tb_user")
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String senha ;
    @Column(precision = 19, scale = 2)
    private BigDecimal saldo;
    @Enumerated(EnumType.STRING)
    private UsuarioTipo tipo;

}
