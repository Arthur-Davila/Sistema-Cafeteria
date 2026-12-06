package com.cafeteria.aplicacao.assinatura.exception;

public class IntegracaoPagamentoIndisponivelException extends RuntimeException {
    public IntegracaoPagamentoIndisponivelException() {
        super("Gateway de pagamento nao configurado");
    }
}
