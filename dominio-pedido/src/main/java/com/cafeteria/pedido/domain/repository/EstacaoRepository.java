package com.cafeteria.pedido.domain.repository;

import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;

import java.util.List;
import java.util.Optional;

public interface EstacaoRepository {

    EstacaoDeProducao salvar(EstacaoDeProducao estacao);

    Optional<EstacaoDeProducao> buscarPorId(EstacaoId id);

    List<EstacaoDeProducao> listarTodas();
}
