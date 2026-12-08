package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FeriadoAssinaturaRepository {
    List<FeriadoAssinatura> listar();

    boolean existeNaData(LocalDate data);

    Optional<FeriadoAssinatura> buscarPorId(Long id);

    FeriadoAssinatura salvar(FeriadoAssinatura feriado);

    void excluir(Long id);
}
