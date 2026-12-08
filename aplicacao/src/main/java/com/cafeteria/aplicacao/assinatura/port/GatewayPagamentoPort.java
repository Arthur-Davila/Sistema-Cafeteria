package com.cafeteria.aplicacao.assinatura.port;

import java.math.BigDecimal;

public interface GatewayPagamentoPort {
    Resultado cobrar(String clienteId, String referencia, BigDecimal valor);

    enum Resultado {
        APROVADO,
        RECUSADO
    }
}
