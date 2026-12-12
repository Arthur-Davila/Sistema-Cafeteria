package com.cafeteria.pedido.domain.repository;

import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import com.cafeteria.compartilhado.domain.PedidoId;

import java.util.List;
import java.util.Optional;

/** Porta de saída do domínio: a implementação fica no módulo cafeteria-persistencia. */
public interface PedidoRepository {

    Pedido salvar(Pedido pedido);

    Optional<Pedido> buscarPorId(PedidoId id);

    List<Pedido> listarPorStatus(StatusPedido status);

    /** Retorna somente pedidos recebidos efetivamente marcados para a fila de espera. */
    List<Pedido> listarEmFilaDeEspera();
}
