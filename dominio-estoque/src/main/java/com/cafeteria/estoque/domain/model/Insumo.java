package com.cafeteria.estoque.domain.model;

public class Insumo {
    private final String codigo;
    private final String nome;
    private final UnidadeMedida unidadeMedida;

    public Insumo(String codigo, String nome, UnidadeMedida unidadeMedida) {
        this.codigo = exigirTexto(codigo, "codigo");
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("unidadeMedida nao pode ser nula");
        }
        this.unidadeMedida = unidadeMedida;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }
}
