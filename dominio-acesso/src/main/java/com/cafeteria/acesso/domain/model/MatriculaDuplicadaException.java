package com.cafeteria.acesso.domain.model;

/** F14 RN1 - Ja existe funcionario com esta matricula. */
public class MatriculaDuplicadaException extends IllegalStateException {
    public MatriculaDuplicadaException(Matricula matricula) {
        super("ja existe funcionario com a matricula " + matricula);
    }
}
