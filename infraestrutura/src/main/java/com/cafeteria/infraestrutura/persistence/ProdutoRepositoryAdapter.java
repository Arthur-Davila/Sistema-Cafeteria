package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.cardapio.domain.repository.ProdutoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProdutoRepositoryAdapter implements ProdutoRepository {

    private final SpringDataProdutoRepository repository;

    public ProdutoRepositoryAdapter(SpringDataProdutoRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existeNomeAtivo(String nome) {
        return repository.existsByNomeIgnoreCaseAndAtivoTrue(nome);
    }

    @Override
    public boolean existeOutroNomeAtivo(String nome, Long id) {
        return repository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(nome, id);
    }

    @Override
    public long contarPorCategoria(Long categoriaId) {
        return repository.countByCategoriaId(categoriaId);
    }

    @Override
    public long contarAtivosPorCategoria(Long categoriaId) {
        return repository.countByCategoriaIdAndAtivoTrue(categoriaId);
    }

    @Override
    public List<Produto> listarAtivosPorCategoria(Long categoriaId) {
        return repository.findByCategoriaIdAndAtivoTrue(categoriaId);
    }

    @Override
    public List<Produto> listarAtivos() {
        return repository.findByAtivoTrue();
    }

    @Override
    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Produto salvar(Produto produto) {
        return repository.save(produto);
    }

    @Override
    public boolean existeInsumoEmFichaTecnica(Long insumoId) {
        return repository.existsInsumoEmFichaTecnica(insumoId);
    }
}
