package com.cafeteria.aplicacao.pagamento;

/** Resultado de uma tentativa de cobrança feita por uma estratégia de pagamento. */
public record ResultadoDaCobranca(boolean aprovada, String referenciaExterna, String motivoDaRecusa) {

    public static ResultadoDaCobranca aprovada(String referenciaExterna) {
        return new ResultadoDaCobranca(true, referenciaExterna, null);
    }

    public static ResultadoDaCobranca recusada(String motivo) {
        return new ResultadoDaCobranca(false, null, motivo);
    }
}
