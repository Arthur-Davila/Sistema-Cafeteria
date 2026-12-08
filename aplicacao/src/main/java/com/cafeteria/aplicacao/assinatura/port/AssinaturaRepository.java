package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.Assinatura;

import java.util.List;
import java.util.Optional;

public interface AssinaturaRepository {
    Optional<Assinatura> buscarPorId(Long id);

    boolean existeClienteComAssinaturaEmAndamento(String clienteId);

    List<Assinatura> listar();

    List<Assinatura> buscarProcessaveis();

    List<Assinatura> buscarPausadas();

    Assinatura salvar(Assinatura assinatura);
}
