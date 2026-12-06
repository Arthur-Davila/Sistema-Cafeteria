package com.cafeteria.aplicacao.assinatura.exception;

public class RecursoAssinaturaNaoEncontradoException extends RuntimeException {
    public RecursoAssinaturaNaoEncontradoException(String recurso) {
        super(recurso + " nao encontrado");
    }
}
