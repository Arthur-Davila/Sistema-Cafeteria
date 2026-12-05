package com.cafeteria.aplicacao.compras.service;

import com.cafeteria.compras.domain.model.ItemOrdemCompra;

import java.math.BigDecimal;

public record ItemOrdemCompraComando(String codigoInsumo, String nomeInsumo, String unidadeMedida,
                                     BigDecimal quantidade, BigDecimal precoUnitario) {

    ItemOrdemCompra paraDominio() {
        return new ItemOrdemCompra(codigoInsumo, nomeInsumo, unidadeMedida, quantidade,
                precoUnitario == null ? BigDecimal.ZERO : precoUnitario);
    }
}
