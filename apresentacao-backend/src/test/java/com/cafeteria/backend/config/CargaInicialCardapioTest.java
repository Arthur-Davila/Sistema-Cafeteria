package com.cafeteria.backend.config;

import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.service.InsumoService;
import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.estoque.domain.model.Insumo;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CargaInicialCardapioTest {

    @Test
    void cadastraOsQuatroProdutosEmUmaBaseVazia() throws Exception {
        CardapioService cardapio = mock(CardapioService.class);
        InsumoService insumos = mock(InsumoService.class);
        when(cardapio.listarTodosProdutos()).thenReturn(List.of());
        when(cardapio.listarCategorias()).thenReturn(List.of());
        when(insumos.listarTodos()).thenReturn(List.of());

        Categoria bebidas = categoria(1L);
        Categoria salgados = categoria(2L);
        when(cardapio.cadastrarCategoria("bebidas", "Bebidas quentes")).thenReturn(bebidas);
        when(cardapio.cadastrarCategoria("salgados", "Salgados e itens de confeitaria"))
                .thenReturn(salgados);

        Map<String, Insumo> insumosSalvos = Map.of(
                "cafe em graos", insumo(1L, "café em grãos"),
                "leite", insumo(2L, "leite"),
                "massa de pao de queijo", insumo(3L, "massa de pão de queijo"),
                "massa de croissant", insumo(4L, "massa de croissant")
        );
        when(insumos.cadastrar(any(Insumo.class))).thenAnswer(invocacao -> {
            Insumo novo = invocacao.getArgument(0);
            return insumosSalvos.get(normalizar(novo.getNome()));
        });

        new CargaInicialCardapio(cardapio, insumos).run(null);

        ArgumentCaptor<String> nomes = ArgumentCaptor.forClass(String.class);
        verify(cardapio, times(4)).cadastrarProduto(nomes.capture(), anyString(),
                anyDouble(), anyLong(), anyInt(), any());
        assertEquals(Set.of("Cappuccino", "Espresso", "Pão de queijo", "Croissant"),
                Set.copyOf(nomes.getAllValues()));
        verify(cardapio, times(2)).cadastrarCategoria(anyString(), anyString());
        verify(insumos, times(4)).cadastrar(any(Insumo.class));
    }

    @Test
    void naoDuplicaProdutosQuandoCardapioJaEstaCompleto() throws Exception {
        CardapioService cardapio = mock(CardapioService.class);
        InsumoService insumos = mock(InsumoService.class);
        List<Produto> produtosExistentes = List.of(
                produto("Cappuccino"),
                produto("Espresso"),
                produto("Pão de queijo"),
                produto("Croissant")
        );
        when(cardapio.listarTodosProdutos()).thenReturn(produtosExistentes);

        new CargaInicialCardapio(cardapio, insumos).run(null);

        verify(cardapio, never()).cadastrarCategoria(anyString(), anyString());
        verify(cardapio, never()).cadastrarProduto(anyString(), anyString(),
                anyDouble(), anyLong(), anyInt(), any());
        verifyNoInteractions(insumos);
    }

    private static Categoria categoria(Long id) {
        Categoria categoria = mock(Categoria.class);
        when(categoria.getId()).thenReturn(id);
        return categoria;
    }

    private static Insumo insumo(Long id, String nome) {
        Insumo insumo = mock(Insumo.class);
        when(insumo.getId()).thenReturn(id);
        when(insumo.getNome()).thenReturn(nome);
        when(insumo.getAtivo()).thenReturn(true);
        return insumo;
    }

    private static Produto produto(String nome) {
        Produto produto = mock(Produto.class);
        when(produto.getNome()).thenReturn(nome);
        return produto;
    }

    private static String normalizar(String nome) {
        return java.text.Normalizer.normalize(nome, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase(java.util.Locale.ROOT);
    }
}
