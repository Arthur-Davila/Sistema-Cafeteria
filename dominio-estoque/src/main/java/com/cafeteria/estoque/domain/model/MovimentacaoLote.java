package com.cafeteria.estoque.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MovimentacaoLote(
        UUID id,
        long sequencia,
        TipoMovimentacaoLote tipo,
        BigDecimal quantidade,
        Instant ocorridoEm,
        String responsavelId,
        String pedidoId,
        String clienteId,
        String observacao) {
}
