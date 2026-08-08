package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.example.domain.Transferencia;
import org.example.utils.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferenciaRepositoryAdapter implements TransferenciaRepositoryPort {

    private final TransferenciaJPARepository jpaRepository;
    private final Converter converter;

    @Override
    public Transferencia save(Transferencia domain) {
        var entity = converter.ConvertTransferenciaDomainToEntity(domain);
        var savedEntity = jpaRepository.save(entity);
        return converter.ConvertTransferenciaEntityToDomain(savedEntity);
    }
}
