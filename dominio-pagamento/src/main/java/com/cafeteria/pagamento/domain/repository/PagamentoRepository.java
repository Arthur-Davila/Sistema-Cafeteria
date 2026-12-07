package com.cafeteria.pagamento.domain.repository;

import com.cafeteria.pagamento.domain.model.Pagamento;

import com.cafeteria.compartilhado.domain.PedidoId;

import java.util.List;
import java.util.Optional;

public interface PagamentoRepository {

    Pagamento salvar(Pagamento pagamento);

    Optional<Pagamento> buscarPorPedido(PedidoId pedidoId);

    /** F06.7: base das consultas do gerente por período (o filtro por data é feito na aplicação). */
    List<Pagamento> listarTodos();
}
