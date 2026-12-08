package com.cafeteria.backend.adapter;

import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.TipoEstacao;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class CardapioProdutoAdapter implements PortaDeCardapio {
    private final CardapioService cardapio;

    public CardapioProdutoAdapter(CardapioService cardapio) {
        this.cardapio = cardapio;
    }

    @Override
    public List<ProdutoDoCardapio> listar() {
        return cardapio.listarCardapioAtivo().stream().map(CardapioProdutoAdapter::mapear).toList();
    }

    @Override
    public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
        return cardapio.listarTodosProdutos().stream()
                .filter(produto -> idParaUuid(produto.getId()).equals(id.valor()))
                .map(CardapioProdutoAdapter::mapear)
                .findFirst();
    }

    public static UUID idParaUuid(Long produtoId) {
        return UUID.nameUUIDFromBytes(("cafeteria-produto-" + produtoId).getBytes(StandardCharsets.UTF_8));
    }

    private static ProdutoDoCardapio mapear(Produto produto) {
        String categoria = produto.getCategoria().getNome();
        int minutos = Math.max(1, produto.getTempoPreparoMinutos());
        return new ProdutoDoCardapio(
                new ProdutoId(idParaUuid(produto.getId())),
                produto.getNome(),
                new Dinheiro(BigDecimal.valueOf(produto.getPreco())),
                minutos,
                determinarEstacao(categoria),
                Boolean.TRUE.equals(produto.getAtivo()),
                produto.getId(),
                categoria);
    }

    private static TipoEstacao determinarEstacao(String categoria) {
        String normalizada = Normalizer.normalize(categoria, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        Set<String> categoriasDeBebida = Set.of("bebida", "bebidas", "cafe", "cafes",
                "cafeteria", "cha", "chas", "suco", "sucos", "drink", "drinks");
        boolean bebida = java.util.Arrays.stream(normalizada.split("[^a-z0-9]+"))
                .anyMatch(categoriasDeBebida::contains);
        return bebida
                ? TipoEstacao.BAR
                : TipoEstacao.COZINHA;
    }
}
