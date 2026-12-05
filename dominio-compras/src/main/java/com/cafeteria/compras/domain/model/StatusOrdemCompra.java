package com.cafeteria.compras.domain.model;

/** Ciclo de vida da ordem: RASCUNHO -> EMITIDA -> RECEBIDA (ou CANCELADA antes de receber). */
public enum StatusOrdemCompra {
    RASCUNHO,
    EMITIDA,
    RECEBIDA,
    CANCELADA
}
