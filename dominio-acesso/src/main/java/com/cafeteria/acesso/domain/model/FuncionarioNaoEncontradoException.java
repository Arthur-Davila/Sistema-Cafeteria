package com.cafeteria.acesso.domain.model;

public class FuncionarioNaoEncontradoException extends RuntimeException {
    public FuncionarioNaoEncontradoException(String matricula) {
        super("funcionario nao encontrado: " + matricula);
    }
}
