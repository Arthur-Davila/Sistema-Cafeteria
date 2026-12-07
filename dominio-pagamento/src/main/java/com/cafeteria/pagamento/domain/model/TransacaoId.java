package com.cafeteria.pagamento.domain.model;

import java.util.Objects;
import java.util.UUID;

public record TransacaoId(UUID valor) {
    public TransacaoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static TransacaoId novo() {
        return new TransacaoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
