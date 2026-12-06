package com.cafeteria.pedido.domain.model;

import java.util.Objects;
import java.util.UUID;

public record EstacaoId(UUID valor) {
    public EstacaoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static EstacaoId novo() {
        return new EstacaoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
