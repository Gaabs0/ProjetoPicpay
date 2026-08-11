package org.example.application.port.out;

import org.example.domain.Transferencia;
import org.example.domain.TransferenciaStatus;

import java.util.Optional;

public interface TransferenciaRepositoryPort {

    Optional<Transferencia> lockById(Long id);

    void updateStatus(Long id, TransferenciaStatus status);
}
