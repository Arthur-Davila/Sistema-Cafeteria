package com.cafeteria.aplicacao.estoque.model;

import com.cafeteria.estoque.domain.model.MovimentacaoLote;

import java.util.List;

public record RelatorioRecall(
        String codigoLote,
        String codigoInsumo,
        String nomeInsumo,
        String fornecedorId,
        List<MovimentacaoLote> consumos) {
    public RelatorioRecall {
        consumos = List.copyOf(consumos);
    }
}
