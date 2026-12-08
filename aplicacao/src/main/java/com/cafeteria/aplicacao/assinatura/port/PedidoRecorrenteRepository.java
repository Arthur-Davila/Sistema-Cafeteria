package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.PedidoRecorrente;

import java.time.LocalDate;
import java.util.List;

public interface PedidoRecorrenteRepository {
    boolean existeParaCiclo(Long assinaturaId, LocalDate dataFaturamento);

    List<PedidoRecorrente> listarPorAssinatura(Long assinaturaId);

    PedidoRecorrente salvar(PedidoRecorrente pedido);
}
