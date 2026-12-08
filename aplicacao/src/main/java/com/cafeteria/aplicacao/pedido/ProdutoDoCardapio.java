package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;

/** Dados do produto necessarios aos contextos de pedido e promocoes. */
public record ProdutoDoCardapio(
        ProdutoId id,
        String nome,
        Dinheiro preco,
        int minutosDePreparo,
        boolean ativo,
        Long promocaoProdutoId,
        String categoria) {

    /** Construtor de compatibilidade para produtos sem vinculo ao catalogo de promocoes. */
    public ProdutoDoCardapio(
            ProdutoId id, String nome, Dinheiro preco, int minutosDePreparo, boolean ativo) {
        this(id, nome, preco, minutosDePreparo, ativo, null, "geral");
    }
}