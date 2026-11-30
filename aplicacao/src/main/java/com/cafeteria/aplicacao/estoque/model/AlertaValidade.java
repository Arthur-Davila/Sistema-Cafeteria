package com.cafeteria.aplicacao.estoque.model;

import com.cafeteria.estoque.domain.model.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlertaValidade(
        String codigoLote,
        String codigoInsumo,
        String nomeInsumo,
        BigDecimal quantidadeDisponivel,
        UnidadeMedida unidadeMedida,
        LocalDate dataValidade,
        long diasAteVencer,
        String fornecedorId) {
}
