package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.pedido.domain.model.SetorDeProducao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/cardapio")
@Tag(name = "Cardapio")
public class CardapioController {

    /**
     * "estacao" e mantido como classificacao de exibicao para a interface existente.
     * "setor" e o setor de producao efetivamente cadastrado no contexto Pedido.
     */
    public record ProdutoDto(
            UUID id,
            String nome,
            BigDecimal preco,
            int minutosDePreparo,
            String estacao,
            String setor,
            Long promocaoProdutoId,
            String categoria) {}

    private final PortaDeCardapio cardapio;
    private final SetorServico setores;

    public CardapioController(PortaDeCardapio cardapio, SetorServico setores) {
        this.cardapio = cardapio;
        this.setores = setores;
    }

    @GetMapping
    @Operation(summary = "Lista os produtos disponiveis para pedidos")
    public List<ProdutoDto> listar() {
        return cardapio.listarAtivos().stream()
                .map(p -> new ProdutoDto(
                        p.id().valor(),
                        p.nome(),
                        p.preco().valor(),
                        p.minutosDePreparo(),
                        estacaoDeExibicao(p.categoria()),
                        setores.setorDoProduto(p.id())
                                .map(SetorDeProducao::nome)
                                .orElse(null),
                        p.promocaoProdutoId(),
                        p.categoria()))
                .toList();
    }

    private static String estacaoDeExibicao(String categoria) {
        String normalizada = Normalizer.normalize(
                        categoria == null ? "" : categoria,
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        Set<String> categoriasDeBebida = Set.of(
                "bebida", "bebidas", "cafe", "cafes",
                "cafeteria", "cha", "chas", "suco", "sucos",
                "drink", "drinks");

        boolean bebida = Arrays.stream(normalizada.split("[^a-z0-9]+"))
                .anyMatch(categoriasDeBebida::contains);

        return bebida ? "BAR" : "COZINHA";
    }
}