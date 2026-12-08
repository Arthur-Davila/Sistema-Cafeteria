package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.estoque.domain.repository.InsumoRepository;
import com.cafeteria.estoque.domain.model.Insumo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InsumoRepositoryAdapter implements InsumoRepository {

    private final SpringDataInsumoRepository repository;

    public InsumoRepositoryAdapter(SpringDataInsumoRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorNome(String nome) {
        return repository.existsByNomeIgnoreCase(nome);
    }

    @Override
    public Optional<Insumo> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Insumo> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Insumo salvar(Insumo insumo) {
        return repository.save(insumo);
    }

    @Override
    public void excluir(Insumo insumo) {
        repository.delete(insumo);
    }
}
