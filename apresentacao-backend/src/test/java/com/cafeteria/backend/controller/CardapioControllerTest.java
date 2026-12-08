package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CardapioControllerTest {

    @Test
    void listaProdutosComDadosDeSetorEPromocao() {
        ProdutoDoCardapio cafe = new ProdutoDoCardapio(
                ProdutoId.novo(), "Caf\u00e9", Dinheiro.reais(12), 3,
                true, 17L, "bebidas");

        ProdutoDoCardapio semSetor = new ProdutoDoCardapio(
                ProdutoId.novo(), "Bolo", Dinheiro.reais(8), 2,
                true, 18L, "salgados");

        PortaDeCardapio cardapio = new PortaDeCardapio() {
            @Override
            public List<ProdutoDoCardapio> listarAtivos() {
                return List.of(cafe, semSetor);
            }

            @Override
            public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
                return listarAtivos().stream()
                        .filter(produto -> produto.id().equals(id))
                        .findFirst();
            }
        };

        SetorServico setores = mock(SetorServico.class);
        when(setores.setorDoProduto(cafe.id()))
                .thenReturn(Optional.of(SetorDeProducao.novo("Bar")));
        when(setores.setorDoProduto(semSetor.id()))
                .thenReturn(Optional.empty());

        List<CardapioController.ProdutoDto> produtos =
                new CardapioController(cardapio, setores).listar();

        assertEquals(2, produtos.size());
        assertEquals(cafe.id().valor(), produtos.get(0).id());
        assertEquals("Caf\u00e9", produtos.get(0).nome());
        assertEquals(0, Dinheiro.reais(12).valor().compareTo(produtos.get(0).preco()));
        assertEquals("BAR", produtos.get(0).estacao());
        assertEquals("Bar", produtos.get(0).setor());
        assertEquals(17L, produtos.get(0).promocaoProdutoId());
        assertEquals("bebidas", produtos.get(0).categoria());

        assertNull(produtos.get(1).setor());
        assertEquals(18L, produtos.get(1).promocaoProdutoId());
        assertEquals("salgados", produtos.get(1).categoria());
    }
}