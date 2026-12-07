package com.cafeteria.aplicacao.checkout;

public enum SituacaoDoCheckout {
    /** Parcelas aprovadas, mas ainda falta pagar parte do valor. */
    PAGAMENTO_PENDENTE,
    /** Pagamento quitado e pedido recebido (já roteado para a produção). */
    CONFIRMADO,
    /** Alguma parcela foi recusada; o pedido continua aguardando pagamento. */
    TRANSACAO_RECUSADA,
    /** Pagou, mas o item esgotou: tudo foi estornado e o pedido cancelado (RN4 do F06). */
    ESTORNADO_POR_FALTA_DE_ESTOQUE
}
