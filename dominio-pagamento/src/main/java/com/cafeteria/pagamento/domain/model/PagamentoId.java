package com.cafeteria.pagamento.domain.model;

import java.util.Objects;
import java.util.UUID;

public record PagamentoId(UUID valor) {
    public PagamentoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static PagamentoId novo() {
        return new PagamentoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
