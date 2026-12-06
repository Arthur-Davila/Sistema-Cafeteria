package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;

import java.util.Map;

/**
 * CONTRATO com o F03 (Estoque FEFO). O F03 faz a baixa dos insumos pela ficha técnica;
 * aqui só pedimos a quantidade de produtos vendáveis e avisamos vendas e devoluções.
 */
public interface PortaDeEstoque {

    int quantidadeFisicaDisponivel(ProdutoId produtoId);

    void baixarPorVenda(PedidoId pedidoId, Map<ProdutoId, Integer> quantidades);

    void devolverPorCancelamento(PedidoId pedidoId, Map<ProdutoId, Integer> quantidades);
}
