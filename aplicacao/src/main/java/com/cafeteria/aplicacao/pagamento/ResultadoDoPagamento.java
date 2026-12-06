package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

/** @param repetida true quando a chave de idempotência já existia: nada foi cobrado de novo. */
public record ResultadoDoPagamento(Pagamento pagamento, Transacao transacao, boolean repetida) {

    public boolean aprovada() {
        return transacao.aprovada();
    }
}
