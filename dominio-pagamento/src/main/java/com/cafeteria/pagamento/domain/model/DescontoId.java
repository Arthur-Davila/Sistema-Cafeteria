package com.cafeteria.pagamento.domain.model;

import java.util.Objects;
import java.util.UUID;

public record DescontoId(UUID valor) {
    public DescontoId {
        Objects.requireNonNull(valor, "O identificador é obrigatório.");
    }

    public static DescontoId novo() {
        return new DescontoId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
