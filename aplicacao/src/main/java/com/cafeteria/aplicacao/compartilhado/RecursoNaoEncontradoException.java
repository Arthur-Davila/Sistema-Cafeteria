package com.cafeteria.aplicacao.compartilhado;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

public class RecursoNaoEncontradoException extends RegraDeNegocioException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
