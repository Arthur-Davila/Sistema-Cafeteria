package com.cafeteria.estoque.domain.repository;

import com.cafeteria.estoque.domain.model.Insumo;

import java.util.List;
import java.util.Optional;

public interface InsumoRepository {

    boolean existePorNome(String nome);

    Optional<Insumo> buscarPorId(Long id);

    List<Insumo> listarTodos();

    Insumo salvar(Insumo insumo);

    void excluir(Insumo insumo);
}
