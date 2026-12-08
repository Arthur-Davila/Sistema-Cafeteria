package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.TipoEstacao;

/** O que o contexto Pedido precisa saber de um produto do cardápio (F12, de outro integrante). */
public record ProdutoDoCardapio(ProdutoId id, String nome, Dinheiro preco, int minutosDePreparo,
                                TipoEstacao estacao, boolean ativo, Long promocaoProdutoId, String categoria) {
    public ProdutoDoCardapio(ProdutoId id, String nome, Dinheiro preco, int minutosDePreparo,
                             TipoEstacao estacao, boolean ativo) {
        this(id, nome, preco, minutosDePreparo, estacao, ativo, null, "geral");
    }
}
