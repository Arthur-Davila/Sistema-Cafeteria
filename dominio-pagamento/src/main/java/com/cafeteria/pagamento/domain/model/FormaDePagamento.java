package com.cafeteria.pagamento.domain.model;

/** Formas aceitas no split de pagamento (RN1 do F06). Cada uma tem uma estratégia na camada de aplicação. */
public enum FormaDePagamento { DINHEIRO, CARTAO_CREDITO, PONTOS_FIDELIDADE }
