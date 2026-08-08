package org.example.adapters.in.web;

import lombok.Data;
import org.example.domain.UsuarioTipo;
@Data

public class UsuarioRequest {
    private String nome;
    private String cpf;
    private String email;
    private UsuarioTipo tipo;
    private String senha ;


}
