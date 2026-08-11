package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.example.domain.Transferencia;
import org.example.domain.TransferenciaStatus;
import org.example.utils.Converter;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TransferenciaRepositoryAdapter implements TransferenciaRepositoryPort {

    private final TransferenciaJPARepository jpaRepository;
    private final Converter converter;

    @Override
    public Optional<Transferencia> lockById(Long id) {
        return jpaRepository.lockById(id).map(converter::ConvertTransferenciaEntityToDomain);
    }

    @Override
    public void updateStatus(Long id, TransferenciaStatus status) {
        if (jpaRepository.updateStatus(id, status) == 0)
            throw new IllegalStateException("Transferência não encontrada ao atualizar status: " + id);
    }
}
