package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

/** Padrão STRATEGY: uma implementação para cada forma de pagamento aceita no split. */
public interface EstrategiaDePagamento {

    FormaDePagamento forma();

    ResultadoDaCobranca cobrar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId);

    void estornar(Transacao transacao);
}
