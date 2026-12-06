package com.cafeteria.aplicacao.promocoes.port;

import com.cafeteria.promocoes.domain.model.Campanha;

import java.util.List;
import java.util.Optional;

public interface CampanhaRepository {
    List<Campanha> listar();
    Optional<Campanha> buscarPorId(Long id);
    Campanha salvar(Campanha campanha);
}
