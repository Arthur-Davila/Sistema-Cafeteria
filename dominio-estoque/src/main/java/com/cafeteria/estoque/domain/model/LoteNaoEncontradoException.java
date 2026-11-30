package com.cafeteria.estoque.domain.model;

public class LoteNaoEncontradoException extends RuntimeException {
    public LoteNaoEncontradoException(String codigoLote) {
        super("Lote nao encontrado: " + codigoLote);
    }
}
