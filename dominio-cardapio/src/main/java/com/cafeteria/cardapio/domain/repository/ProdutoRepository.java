package com.cafeteria.cardapio.domain.repository;

import com.cafeteria.cardapio.domain.model.Produto;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository {

    boolean existeNomeAtivo(String nome);

    boolean existeOutroNomeAtivo(String nome, Long id);

    long contarPorCategoria(Long categoriaId);

    long contarAtivosPorCategoria(Long categoriaId);

    List<Produto> listarAtivosPorCategoria(Long categoriaId);

    List<Produto> listarAtivos();

    List<Produto> listarTodos();

    Optional<Produto> buscarPorId(Long id);

    Produto salvar(Produto produto);

    boolean existeInsumoEmFichaTecnica(Long insumoId);
}
