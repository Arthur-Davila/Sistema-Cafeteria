package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.util.Objects;

/**
 * Item do pedido. Guarda uma "foto" do nome, do preço e do tempo de preparo do produto no momento da compra,
 * para que mudanças posteriores no cardápio não alterem pedidos já feitos.
 */
public record ItemPedido(ProdutoId produtoId, String nomeProduto, Dinheiro precoUnitario, int quantidade,
                         int minutosDePreparo, TipoEstacao estacao) {

    public ItemPedido {
        Objects.requireNonNull(produtoId, "O produto é obrigatório.");
        Objects.requireNonNull(precoUnitario, "O preço é obrigatório.");
        Objects.requireNonNull(estacao, "A estação de produção é obrigatória.");
        if (nomeProduto == null || nomeProduto.isBlank()) {
            throw new RegraDeNegocioException("O nome do produto é obrigatório.");
        }
        if (!precoUnitario.ehPositivo()) {
            throw new RegraDeNegocioException("O preço do produto deve ser maior que zero.");
        }
        if (quantidade < 1) {
            throw new RegraDeNegocioException("A quantidade deve ser de pelo menos 1.");
        }
        if (minutosDePreparo < 1) {
            throw new RegraDeNegocioException("O tempo de preparo deve ser de pelo menos 1 minuto.");
        }
    }

    public Dinheiro subtotal() {
        return precoUnitario.multiplicar(quantidade);
    }

    public int minutosTotaisDePreparo() {
        return minutosDePreparo * quantidade;
    }

    public ItemPedido comQuantidade(int novaQuantidade) {
        return new ItemPedido(produtoId, nomeProduto, precoUnitario, novaQuantidade, minutosDePreparo, estacao);
    }
}
