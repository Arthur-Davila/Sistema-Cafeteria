package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.PlanoAssinatura;

import java.util.List;
import java.util.Optional;

public interface PlanoAssinaturaRepository {
    List<PlanoAssinatura> listar();

    Optional<PlanoAssinatura> buscarPorId(Long id);

    Optional<PlanoAssinatura> buscarPorNome(String nome);

    PlanoAssinatura salvar(PlanoAssinatura plano);
}
