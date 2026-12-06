package com.cafeteria.pedido.domain.model;

/**
 * Ciclo de vida do pedido.
 * AGUARDANDO_PAGAMENTO é o estado do carrinho antes de pagar (decisão do grupo: ver docs/requisitos/F04).
 */
public enum StatusPedido {
    AGUARDANDO_PAGAMENTO, RECEBIDO, EM_PREPARO, PRONTO, ENTREGUE, CANCELADO
}
