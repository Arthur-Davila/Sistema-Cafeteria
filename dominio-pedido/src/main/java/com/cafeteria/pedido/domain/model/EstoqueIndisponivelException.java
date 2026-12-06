package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

public class EstoqueIndisponivelException extends RegraDeNegocioException {

    public EstoqueIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
