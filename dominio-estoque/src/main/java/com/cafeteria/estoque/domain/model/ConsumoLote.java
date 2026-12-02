package com.cafeteria.estoque.domain.model;

import java.math.BigDecimal;

public record ConsumoLote(
        String codigoLote,
        String codigoInsumo,
        String fornecedorId,
        UnidadeMedida unidadeMedida,
        BigDecimal quantidade) {
}
