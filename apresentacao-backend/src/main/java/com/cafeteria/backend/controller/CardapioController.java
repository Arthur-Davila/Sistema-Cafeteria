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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cardapio")
@Tag(name = "Cardápio")
public class CardapioController {
    /** {@code setor} é o nome do setor que produz o produto, ou null se ainda não foi ligado a um setor. */
    public record ProdutoDto(UUID id, String nome, BigDecimal preco, int minutosDePreparo, String setor) {}

    private final PortaDeCardapio cardapio;
    private final SetorServico setores;

    public CardapioController(PortaDeCardapio cardapio, SetorServico setores) {
        this.cardapio = cardapio;
        this.setores = setores;
    }

    @GetMapping
    @Operation(summary = "Lista os produtos disponíveis para pedidos")
    public List<ProdutoDto> listar() {
        return cardapio.listarAtivos().stream()
                .map(p -> new ProdutoDto(p.id().valor(), p.nome(), p.preco().valor(), p.minutosDePreparo(),
                        setores.setorDoProduto(p.id()).map(SetorDeProducao::nome).orElse(null)))
                .toList();
    }
}
