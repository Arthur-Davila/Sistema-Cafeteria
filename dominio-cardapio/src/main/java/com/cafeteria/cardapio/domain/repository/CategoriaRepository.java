package com.cafeteria.cardapio.domain.repository;

import com.cafeteria.cardapio.domain.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {

    boolean existePorNome(String nome);

    Optional<Categoria> buscarPorId(Long id);

    List<Categoria> listarTodas();

    Categoria salvar(Categoria categoria);

    void excluir(Categoria categoria);
}
