package com.cafeteria.compras.domain.model;

/**  " + id */
public class OrdemCompraNaoEncontradaException extends RuntimeException {
    public OrdemCompraNaoEncontradaException(String id) {
        super("ordem de compra nao encontrada: " + id);
    }
}
