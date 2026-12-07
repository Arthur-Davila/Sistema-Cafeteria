package com.cafeteria.pagamento.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CaixaId(UUID valor) {
    public CaixaId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static CaixaId novo() {
        return new CaixaId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
