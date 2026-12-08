package com.cafeteria.compras.domain.model;

/** F16 RN1 - CNPJ ja cadastrado. */
public class CnpjDuplicadoException extends IllegalStateException {
    public CnpjDuplicadoException(Cnpj cnpj) {
        super("ja existe fornecedor com o CNPJ " + cnpj.formatado());
    }
}
