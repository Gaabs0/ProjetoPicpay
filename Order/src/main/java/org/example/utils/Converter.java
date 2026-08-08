package org.example.utils;

import org.example.adapters.in.web.UsuarioRequest;
import org.example.adapters.in.web.UsuarioResponse;
import org.example.adapters.out.Db.TransferenciaEntity;
import org.example.adapters.out.Db.UsuarioEntity;
import org.example.domain.Transferencia;
import org.example.domain.Usuario;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class Converter {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public String writeValueAsString(Object source) throws JsonProcessingException {
        return objectMapper.writeValueAsString(source);
    }
    public Usuario ConvertUsuarioRequestToDomain(UsuarioRequest request){
        return Usuario.builder()
                .nome(request.getNome())
                .cpf(request.getCpf())
                .email(request.getEmail())
                .senha(request.getSenha())
                .tipo(request.getTipo())
                .saldo(BigDecimal.ZERO)
                .build();

    }

    public UsuarioEntity ConvertUsuarioDomainToEntity(Usuario domain){
        return UsuarioEntity.builder()
                .nome(domain.getNome())
                .cpf(domain.getCpf())
                .email(domain.getEmail())
                .senha(domain.getSenha())
                .tipo(domain.getTipo())
                .saldo(domain.getSaldo())
                .build();
    }

    public Usuario ConvertUsuarioEntityToDomain(UsuarioEntity entity){
        return Usuario.builder()
                .id(entity.getId())
                .cpf(entity.getCpf())
                .nome(entity.getNome())
                .email(entity.getEmail())
                .senha(entity.getSenha())
                .saldo(entity.getSaldo())
                .tipo(entity.getTipo())
                .build();
    }

    public TransferenciaEntity ConvertTransferenciaDomainToEntity(Transferencia domain){
        return TransferenciaEntity.builder()
                .id(domain.getId())
                .payerId(domain.getPayerId())
                .payeeId(domain.getPayeeId())
                .valor(domain.getValor())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public Transferencia ConvertTransferenciaEntityToDomain(TransferenciaEntity entity){
        return Transferencia.builder()
                .id(entity.getId())
                .payerId(entity.getPayerId())
                .payeeId(entity.getPayeeId())
                .valor(entity.getValor())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public UsuarioResponse ConvertUsuarioDomainToResponse(Usuario domain){
        return UsuarioResponse.builder()
                .id(domain.getId())
                .nome(domain.getNome())
                .cpf(domain.getCpf())
                .email(domain.getEmail())
                .saldo(domain.getSaldo())
                .tipo(domain.getTipo())
                .build();
    }
}
