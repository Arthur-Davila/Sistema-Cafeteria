package com.cafeteria.compras.domain.model;

/** F10 RN2 - Fornecedor inativo ou com conta a pagar atrasada. */
public class FornecedorInaptoException extends IllegalStateException {
    public FornecedorInaptoException(String motivo) {
        super(motivo);
    }
}
