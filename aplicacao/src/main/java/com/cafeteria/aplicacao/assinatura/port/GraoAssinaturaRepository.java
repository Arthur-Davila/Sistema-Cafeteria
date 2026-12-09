package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.TorraCafe;

import java.util.List;
import java.util.Optional;

public interface GraoAssinaturaRepository {
    Optional<GraoAssinatura> buscarPorId(Long id);

    List<GraoAssinatura> listar();

    List<GraoAssinatura> buscarDisponiveisPorTorra(TorraCafe torra);

    GraoAssinatura salvar(GraoAssinatura grao);

    void excluir(Long id);
}
