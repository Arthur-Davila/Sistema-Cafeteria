package com.cafeteria.compartilhado.domain;

/** Violação de uma regra de negócio (RN). A mensagem é pensada para ser exibida ao usuário. */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
