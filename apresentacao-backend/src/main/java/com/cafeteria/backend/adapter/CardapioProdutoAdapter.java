package com.cafeteria.backend.adapter;

import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CardapioProdutoAdapter implements PortaDeCardapio {
    private final CardapioService cardapio;

    public CardapioProdutoAdapter(CardapioService cardapio) {
        this.cardapio = cardapio;
    }

    @Override
    public List<ProdutoDoCardapio> listarAtivos() {
        return cardapio.listarCardapioAtivo().stream()
                .map(CardapioProdutoAdapter::mapear)
                .toList();
    }

    @Override
    public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
        return cardapio.listarTodosProdutos().stream()
                .filter(produto -> idParaUuid(produto.getId()).equals(id.valor()))
                .map(CardapioProdutoAdapter::mapear)
                .findFirst();
    }

    public static UUID idParaUuid(Long produtoId) {
        return UUID.nameUUIDFromBytes(
                ("cafeteria-produto-" + produtoId).getBytes(StandardCharsets.UTF_8));
    }

    private static ProdutoDoCardapio mapear(Produto produto) {
        String categoria = produto.getCategoria() == null
                || produto.getCategoria().getNome() == null
                ? "geral"
                : produto.getCategoria().getNome();

        int minutos = Math.max(1, produto.getTempoPreparoMinutos());

        return new ProdutoDoCardapio(
                new ProdutoId(idParaUuid(produto.getId())),
                produto.getNome(),
                new Dinheiro(BigDecimal.valueOf(produto.getPreco())),
                minutos,
                Boolean.TRUE.equals(produto.getAtivo()),
                produto.getId(),
                categoria);
    }
}