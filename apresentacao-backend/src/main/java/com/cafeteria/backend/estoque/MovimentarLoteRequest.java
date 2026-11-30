package com.cafeteria.backend.estoque;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentarLoteRequest(
        BigDecimal quantidade,
        LocalDate dataTorra,
        String responsavelId,
        String observacao) {
}
