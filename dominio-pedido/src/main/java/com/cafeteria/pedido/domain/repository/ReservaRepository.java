package com.cafeteria.pedido.domain.repository;

import com.cafeteria.pedido.domain.model.ReservaDeEstoque;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;

import java.time.Instant;
import java.util.List;

public interface ReservaRepository {

    ReservaDeEstoque salvar(ReservaDeEstoque reserva);

    List<ReservaDeEstoque> listarPorPedido(PedidoId pedidoId);

    /** Reservas ativas e dentro do prazo para o produto. */
    List<ReservaDeEstoque> listarAtivasPorProduto(ProdutoId produtoId, Instant agora);
}
