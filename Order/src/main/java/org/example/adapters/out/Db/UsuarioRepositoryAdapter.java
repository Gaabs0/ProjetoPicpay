package org.example.adapters.out.Db;

import lombok.RequiredArgsConstructor;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.Usuario;
import org.example.utils.Converter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort
{
    private final UsuarioJPARepository jpaRepository;
    private final Converter converter;
    @Override

    public Usuario save(Usuario domain) {
        var entity = converter.ConvertUsuarioDomainToEntity(domain);
        var savedEntity = jpaRepository.save(entity);
        return converter.ConvertUsuarioEntityToDomain(savedEntity);
    }

    @Override
    public Boolean validEmail(String email) {
        return !jpaRepository.existsByEmail(email);
    }

    @Override
    public Boolean validCpf(String cpf){
        return !jpaRepository.existsByCpf(cpf);
    }

    @Override
    @Transactional
    public void addBalance(Long id, BigDecimal balance) {
        if (jpaRepository.addBalance(id, balance) == 0)
            throw new IllegalArgumentException("Usuário não encontrado.");
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(converter::ConvertUsuarioEntityToDomain);
    }
}
