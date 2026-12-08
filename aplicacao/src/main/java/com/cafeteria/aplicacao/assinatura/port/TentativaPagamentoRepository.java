package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.TentativaPagamento;

import java.util.List;

public interface TentativaPagamentoRepository {
    List<TentativaPagamento> listarPorAssinatura(Long assinaturaId);

    TentativaPagamento salvar(TentativaPagamento tentativa);
}
