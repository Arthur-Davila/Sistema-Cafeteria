package com.cafeteria.aplicacao.assinatura.model;

import java.math.BigDecimal;

public record CotacaoAssinatura(
        BigDecimal valorBase,
        int descontoProgressivoPercentual,
        BigDecimal valorPlanoComDesconto,
        BigDecimal valorFrete,
        BigDecimal valorTotal) {
}
