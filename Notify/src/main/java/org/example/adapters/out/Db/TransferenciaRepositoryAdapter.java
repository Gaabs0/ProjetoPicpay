package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.TransferenciaRepositoryPort;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferenciaRepositoryAdapter implements TransferenciaRepositoryPort {

    private final TransferenciaJPARepository jpaRepository;

    @Override
    public boolean markNotified(Long id) {
        return jpaRepository.markNotified(id) > 0;
    }
}
