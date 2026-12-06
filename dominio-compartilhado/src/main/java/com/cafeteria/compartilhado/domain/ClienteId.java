package com.cafeteria.compartilhado.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador tipado. Contextos diferentes se referenciam apenas por identificador (kernel compartilhado). */
public record ClienteId(UUID valor) {

    public ClienteId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static ClienteId novo() {
        return new ClienteId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
