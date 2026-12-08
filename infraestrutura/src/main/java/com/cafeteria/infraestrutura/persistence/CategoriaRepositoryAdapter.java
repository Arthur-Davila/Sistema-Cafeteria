package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.repository.CategoriaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryAdapter implements CategoriaRepository {

    private final SpringDataCategoriaRepository repository;

    public CategoriaRepositoryAdapter(SpringDataCategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorNome(String nome) {
        return repository.existsByNomeIgnoreCase(nome);
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Categoria> listarTodas() {
        return repository.findAll();
    }

    @Override
    public Categoria salvar(Categoria categoria) {
        return repository.save(categoria);
    }

    @Override
    public void excluir(Categoria categoria) {
        repository.delete(categoria);
    }
}
