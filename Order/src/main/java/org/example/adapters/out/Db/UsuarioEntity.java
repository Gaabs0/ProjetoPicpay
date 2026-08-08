package org.example.adapters.out.Db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Data;
import org.example.domain.UsuarioTipo;
@Data
@Builder
@Entity
@Table(name = "tb_user")
public class UsuarioEntity {
    @Id
    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String senha ;
    private Double saldo;
    private UsuarioTipo tipo;

}
