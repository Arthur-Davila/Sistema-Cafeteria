package com.cafeteria.compartilhado.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador tipado. Contextos diferentes se referenciam apenas por identificador (kernel compartilhado). */
public record PedidoId(UUID valor) {

    public PedidoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static PedidoId novo() {
        return new PedidoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
