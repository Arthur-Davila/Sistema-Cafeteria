package com.cafeteria.backend.estoque;

import java.math.BigDecimal;

public record ConsumirEstoqueRequest(
        String codigoInsumo,
        BigDecimal quantidade,
        String pedidoId,
        String clienteId,
        String responsavelId) {
}
