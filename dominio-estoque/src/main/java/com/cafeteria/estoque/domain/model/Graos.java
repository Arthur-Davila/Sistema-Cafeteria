package com.cafeteria.estoque.domain.model;

public final class Graos extends Insumo {
    public Graos(String codigo, String nome) {
        super(codigo, nome, UnidadeMedida.QUILOGRAMA);
    }
}
