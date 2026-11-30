package com.cafeteria.estoque.domain.model;

public enum UnidadeMedida {

    GRAMA("g"),
    QUILOGRAMA("kg"),
    MILILITRO("ml"),
    LITRO("L"),
    UNIDADE("un");

    private final String sigla;

    UnidadeMedida(String sigla) {
        this.sigla = sigla;
    }

    public String getSigla() {
        return sigla;
    }
}