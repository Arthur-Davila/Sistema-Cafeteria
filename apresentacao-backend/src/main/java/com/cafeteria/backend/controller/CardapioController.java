package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cardapio")
@Tag(name = "Cardápio")
public class CardapioController {
    public record ProdutoDto(UUID id, String nome, BigDecimal preco, int minutosDePreparo, String estacao,
                             Long promocaoProdutoId, String categoria) {
        static ProdutoDto de(ProdutoDoCardapio produto) {
            return new ProdutoDto(produto.id().valor(), produto.nome(), produto.preco().valor(),
                    produto.minutosDePreparo(), produto.estacao().name(), produto.promocaoProdutoId(),
                    produto.categoria());
        }
    }

    private final PortaDeCardapio cardapio;

    public CardapioController(PortaDeCardapio cardapio) {
        this.cardapio = cardapio;
    }

    @GetMapping
    @Operation(summary = "Lista os produtos disponíveis para pedidos")
    public List<ProdutoDto> listar() {
        return cardapio.listar().stream()
                .filter(ProdutoDoCardapio::ativo)
                .map(ProdutoDto::de)
                .toList();
    }
}
