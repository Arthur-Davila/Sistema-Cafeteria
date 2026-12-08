package com.cafeteria.aplicacao.promocoes.model;

import java.math.BigDecimal;
import java.util.List;

public record ResultadoCarrinho(
        String carrinhoId,
        List<ItemResultado> itens,
        BigDecimal subtotal,
        BigDecimal descontosCampanhas,
        BigDecimal descontoCupom,
        BigDecimal total,
        List<String> campanhasAplicadas,
        String cupomAplicado,
        boolean happyHourAplicado) {
    public record ItemResultado(
            Long produtoId,
            String nome,
            int quantidade,
            BigDecimal precoUnitario,
            BigDecimal descontoUnitario,
            BigDecimal subtotal,
            BigDecimal total) {
    }
}
