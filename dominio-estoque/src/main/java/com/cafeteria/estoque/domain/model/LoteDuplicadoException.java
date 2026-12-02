package com.cafeteria.estoque.domain.model;

public class LoteDuplicadoException extends RuntimeException {
    public LoteDuplicadoException(String codigoLote) {
        super("Ja existe um lote com o codigo: " + codigoLote);
    }
}
