package com.cafeteria.compras.domain.model;

/**  " + id */
public class FornecedorNaoEncontradoException extends RuntimeException {
    public FornecedorNaoEncontradoException(String id) {
        super("fornecedor nao encontrado: " + id);
    }
}
