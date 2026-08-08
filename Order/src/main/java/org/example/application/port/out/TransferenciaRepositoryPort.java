package org.example.application.port.out;

import org.example.domain.Transferencia;

public interface TransferenciaRepositoryPort {
    Transferencia save(Transferencia domain);
}
