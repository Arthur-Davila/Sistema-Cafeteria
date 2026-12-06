package com.cafeteria.pedido.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ReservaId(UUID valor) {
    public ReservaId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static ReservaId novo() {
        return new ReservaId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
