package com.cafeteria.acesso.domain.model;

/** Matricula ou senha incorreta, ou funcionario inativo. A mensagem nao diz qual, de proposito. */
public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        super("matricula ou senha invalida");
    }
}
