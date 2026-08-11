package org.example.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.adapters.out.Db.TransferenciaEntity;
import org.example.domain.Transferencia;
import org.springframework.stereotype.Component;

@Component
public class Converter {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public String writeValueAsString(Object source) throws JsonProcessingException {
        return objectMapper.writeValueAsString(source);
    }

    public <T> T readValue(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("JSON inválido para " + type.getSimpleName() + ": " + json, e);
        }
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
}
