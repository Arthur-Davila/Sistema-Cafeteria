package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.Dinheiro;

/**
 * Porta para a adquirente de cartão. A chave de idempotência vai junto: a adquirente real também a usa
 * para não cobrar duas vezes. No trabalho acadêmico a implementação é simulada.
 */
public interface PortaDoGatewayDeCartao {

    record Resposta(boolean aprovada, String referencia, String motivoDaRecusa) {
    }

    Resposta autorizar(Dinheiro valor, String chaveDeIdempotencia);

    void estornar(String referencia);
}
