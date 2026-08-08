package org.example.adapters.in.web;

import lombok.Builder;
import lombok.Data;
import org.example.domain.UsuarioTipo;
@Data
@Builder
public class UsuarioResponse {
    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private Double saldo;
    private UsuarioTipo tipo;
}
