package com.cafeteria.backend.simulado;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.aplicacao.pedido.PortaDeEstoque;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** SIMULAÇÃO do F03 (Estoque FEFO, de outro integrante): quantidades em memória. */
public class EstoqueSimulado implements PortaDeEstoque {

    private final Map<ProdutoId, Integer> quantidades = new ConcurrentHashMap<>();

    public EstoqueSimulado() {
        quantidades.put(CardapioSimulado.CAPPUCCINO.id(), 100);
        quantidades.put(CardapioSimulado.ESPRESSO.id(), 100);
        quantidades.put(CardapioSimulado.PAO_DE_QUEIJO.id(), 100);
        quantidades.put(CardapioSimulado.CROISSANT.id(), 5);
    }

    public EstoqueSimulado(List<ProdutoDoCardapio> produtos) {
        produtos.forEach(produto -> quantidades.put(produto.id(), 100));
    }

    @Override
    public int quantidadeFisicaDisponivel(ProdutoId produtoId) {
        return quantidades.computeIfAbsent(produtoId, ignored -> 100);
    }

    @Override
    public void baixarPorVenda(PedidoId pedidoId, Map<ProdutoId, Integer> itens) {
        itens.forEach((produto, qtd) -> quantidades.merge(produto, -qtd, Integer::sum));
    }

    @Override
    public void devolverPorCancelamento(PedidoId pedidoId, Map<ProdutoId, Integer> itens) {
        itens.forEach((produto, qtd) -> quantidades.merge(produto, qtd, Integer::sum));
    }
}
