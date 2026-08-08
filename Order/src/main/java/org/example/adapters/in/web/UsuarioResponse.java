package org.example.adapters.in.web;

import lombok.Builder;
import lombok.Data;
import org.example.domain.UsuarioTipo;

import java.math.BigDecimal;
@Data
@Builder
public class UsuarioResponse {
    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private BigDecimal saldo;
    private UsuarioTipo tipo;
}
