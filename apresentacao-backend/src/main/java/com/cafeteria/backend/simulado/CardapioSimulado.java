package com.cafeteria.backend.simulado;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * SIMULAÇÃO do F12 (Cardápio, de outro integrante). Troque por uma implementação real da PortaDeCardapio
 * quando o F12 existir: nada mais no sistema precisa mudar.
 */
public class CardapioSimulado implements PortaDeCardapio {

    public static final ProdutoDoCardapio CAPPUCCINO = produto("Cappuccino", 12, 3);
    public static final ProdutoDoCardapio ESPRESSO = produto("Espresso", 8, 2);
    public static final ProdutoDoCardapio PAO_DE_QUEIJO = produto("Pão de queijo", 6, 4);
    public static final ProdutoDoCardapio CROISSANT = produto("Croissant", 10, 2);

    public static final List<ProdutoDoCardapio> PRODUTOS = List.of(CAPPUCCINO, ESPRESSO, PAO_DE_QUEIJO, CROISSANT);

    @Override
    public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
        return PRODUTOS.stream().filter(p -> p.id().equals(id)).findFirst();
    }

    @Override
    public List<ProdutoDoCardapio> listarAtivos() {
        return PRODUTOS.stream().filter(ProdutoDoCardapio::ativo).toList();
    }

    private static ProdutoDoCardapio produto(String nome, int preco, int minutos) {
        // id estável (derivado do nome) para sobreviver a reinícios da aplicação
        ProdutoId id = new ProdutoId(UUID.nameUUIDFromBytes(nome.getBytes(StandardCharsets.UTF_8)));
        return new ProdutoDoCardapio(id, nome, Dinheiro.reais(preco), minutos, true);
    }
}
