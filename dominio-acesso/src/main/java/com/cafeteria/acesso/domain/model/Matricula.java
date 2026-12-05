package com.cafeteria.acesso.domain.model;

/**
 * Objeto de valor da matricula do funcionario.
 * Letras e numeros, de 3 a 20 caracteres, guardada em maiusculas.
 */
public record Matricula(String valor) {

    public Matricula {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("matricula nao pode ser vazia");
        }
        valor = valor.trim().toUpperCase();
        if (!valor.matches("[A-Z0-9]{3,20}")) {
            throw new IllegalArgumentException(
                    "matricula deve ter de 3 a 20 letras ou numeros, sem espacos");
        }
    }

    @Override
    public String toString() {
        return valor;
    }
}
