package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.port.in.UsuarioUseCase;
import org.example.application.port.out.UsuarioRepositoryPort;
import org.example.domain.Usuario;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class  UsuarioService implements UsuarioUseCase {
    private final UsuarioRepositoryPort repository;
    @Override
    public Usuario createuser (Usuario domain) {

        if(!repository.validEmail(domain.getEmail()))
            throw new IllegalArgumentException("Email já existente");

        if(!repository.validCpf(domain.getCpf()))
            throw new IllegalArgumentException("CPF já existente.");

        return repository.save(domain);
    }

    @Override
    public void AddBalance(Long id, BigDecimal balance) {

        if(id == null)
            throw new IllegalArgumentException("Id do usuário é obrigatório.");

        if(balance == null || balance.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("O valor do depósito deve ser maior que zero.");

        // A coluna é NUMERIC(19,2): um valor com mais casas seria arredondado em
        // silêncio pelo banco. Recusar é melhor do que creditar um valor diferente
        // do que o cliente pediu.
        if(balance.scale() > 2)
            throw new IllegalArgumentException("O valor do depósito não pode ter mais de duas casas decimais.");

        repository.addBalance(id, balance);
    }

}
