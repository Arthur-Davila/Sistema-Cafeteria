package com.cafeteria.compartilhado.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador tipado. Contextos diferentes se referenciam apenas por identificador (kernel compartilhado). */
public record FuncionarioId(UUID valor) {

    public FuncionarioId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static FuncionarioId novo() {
        return new FuncionarioId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
