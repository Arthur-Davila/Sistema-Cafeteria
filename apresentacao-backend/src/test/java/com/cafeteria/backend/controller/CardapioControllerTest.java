package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.TipoEstacao;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardapioControllerTest {

    @Test
    void listaSomenteProdutosAtivosComDadosParaAInterface() {
        ProdutoDoCardapio ativo = new ProdutoDoCardapio(
                ProdutoId.novo(), "Café", Dinheiro.reais(12), 3, TipoEstacao.BAR, true, 17L, "bebidas");
        ProdutoDoCardapio inativo = new ProdutoDoCardapio(
                ProdutoId.novo(), "Produto indisponível", Dinheiro.reais(8), 2, TipoEstacao.BAR, false);
        PortaDeCardapio cardapio = new PortaDeCardapio() {
            @Override
            public List<ProdutoDoCardapio> listar() {
                return List.of(ativo, inativo);
            }

            @Override
            public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
                return List.of(ativo, inativo).stream().filter(produto -> produto.id().equals(id)).findFirst();
            }
        };

        List<CardapioController.ProdutoDto> produtos = new CardapioController(cardapio).listar();

        assertEquals(1, produtos.size());
        assertEquals(ativo.id().valor(), produtos.get(0).id());
        assertEquals("Café", produtos.get(0).nome());
        assertEquals(0, Dinheiro.reais(12).valor().compareTo(produtos.get(0).preco()));
        assertEquals(17L, produtos.get(0).promocaoProdutoId());
        assertEquals("bebidas", produtos.get(0).categoria());
    }
}
