package com.cafeteria.pedido.domain.model;

import java.util.Objects;
import java.util.UUID;

public record SetorId(UUID valor) {
    public SetorId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static SetorId novo() {
        return new SetorId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
