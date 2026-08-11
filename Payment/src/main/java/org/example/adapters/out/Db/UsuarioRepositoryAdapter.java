package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJPARepository jpaRepository;

    @Override
    public boolean debit(Long id, BigDecimal value) {
        return jpaRepository.debit(id, value) > 0;
    }

    @Override
    public void credit(Long id, BigDecimal value) {
        if (jpaRepository.credit(id, value) == 0)
            throw new IllegalStateException("Recebedor não encontrado ao creditar: " + id);
    }
}
