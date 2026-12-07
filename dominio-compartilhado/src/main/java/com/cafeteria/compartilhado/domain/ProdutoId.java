package com.cafeteria.compartilhado.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador tipado. Contextos diferentes se referenciam apenas por identificador (kernel compartilhado). */
public record ProdutoId(UUID valor) {

    public ProdutoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static ProdutoId novo() {
        return new ProdutoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
