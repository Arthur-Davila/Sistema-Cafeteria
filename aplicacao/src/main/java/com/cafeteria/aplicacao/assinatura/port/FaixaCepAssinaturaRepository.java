package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;

import java.util.List;
import java.util.Optional;

public interface FaixaCepAssinaturaRepository {
    List<FaixaCepAssinatura> listar();

    Optional<FaixaCepAssinatura> buscarPorId(Long id);

    FaixaCepAssinatura salvar(FaixaCepAssinatura faixa);

    void excluir(Long id);
}
