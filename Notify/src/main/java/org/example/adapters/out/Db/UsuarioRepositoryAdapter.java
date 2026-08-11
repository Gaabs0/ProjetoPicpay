package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.Usuario;
import org.example.utils.Converter;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJPARepository jpaRepository;
    private final Converter converter;

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(converter::ConvertUsuarioEntityToDomain);
    }
}
