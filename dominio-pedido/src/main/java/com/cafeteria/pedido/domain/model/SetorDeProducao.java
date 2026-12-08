package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.util.Objects;

/**
 * Setor produtivo cadastrado pelo gerente (por exemplo Bar, Cozinha, Confeitaria). Cada produto do cardápio é
 * ligado a um setor, e o pedido é roteado para as estações do setor do produto (F04.4).
 */
public class SetorDeProducao {

    private final SetorId id;
    private String nome;
    private boolean ativo;

    private SetorDeProducao(SetorId id, String nome, boolean ativo) {
        this.id = Objects.requireNonNull(id);
        this.nome = validarNome(nome);
        this.ativo = ativo;
    }

    public static SetorDeProducao novo(String nome) {
        return new SetorDeProducao(SetorId.novo(), nome, true);
    }

    public static SetorDeProducao reconstituir(SetorId id, String nome, boolean ativo) {
        return new SetorDeProducao(id, nome, ativo);
    }

    public void renomear(String novoNome) {
        this.nome = validarNome(novoNome);
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("O nome do setor é obrigatório.");
        }
        return nome.trim();
    }

    public SetorId id() { return id; }
    public String nome() { return nome; }
    public boolean ativo() { return ativo; }
}
