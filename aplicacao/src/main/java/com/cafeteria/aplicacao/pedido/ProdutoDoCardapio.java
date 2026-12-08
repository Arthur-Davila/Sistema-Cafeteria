package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;

/** O que o contexto Pedido precisa saber de um produto do cardápio (F12, de outro integrante). */
public record ProdutoDoCardapio(ProdutoId id, String nome, Dinheiro preco, int minutosDePreparo,
                                boolean ativo) {
}
