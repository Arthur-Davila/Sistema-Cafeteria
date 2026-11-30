package com.cafeteria.backend.estoque;

import com.cafeteria.estoque.domain.model.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceberLoteRequest(
        String codigoLote,
        String codigoInsumo,
        String nomeInsumo,
        UnidadeMedida unidadeMedida,
        BigDecimal quantidade,
        LocalDate dataEntrada,
        LocalDate dataValidade,
        LocalDate dataTorra,
        String fornecedorId,
        String recebidoPor) {
}
