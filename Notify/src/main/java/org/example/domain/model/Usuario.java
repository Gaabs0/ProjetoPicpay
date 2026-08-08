package org.example.domain.model;

import java.math.BigDecimal;

/**
 * Entidade de domínio representando um usuário (comum ou lojista).
 * Não possui NENHUMA dependência de framework, JPA ou HTTP —
 * é puro Java, coerente com a camada de domínio na arquitetura hexagonal.
 */
public class Usuario {

    private final Long id;
    private final String fullName;
    private final String cpf;
    private final String email;
    private final UsuarioTipo tipo;
    private BigDecimal balance;

    public Usuario(Long id, String fullName, String cpf, String email, UsuarioTipo tipo, BigDecimal balance) {
        this.id = id;
        this.fullName = fullName;
        this.cpf = cpf;
        this.email = email;
        this.tipo = tipo;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public UsuarioTipo getType() {
        return tipo;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean islojista() {
        return this.tipo == UsuarioTipo.LOJISTA;
    }

    public void debito(BigDecimal amount) {
        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente para o usuário " + id);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void credito(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }
}
