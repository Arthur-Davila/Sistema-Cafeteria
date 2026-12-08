package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.PlanoAssinaturaRepository;
import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PlanoAssinaturaRepositoryAdapter implements PlanoAssinaturaRepository {
    private final SpringDataPlanoAssinaturaRepository repository;

    public PlanoAssinaturaRepositoryAdapter(SpringDataPlanoAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<PlanoAssinatura> listar() {
        return repository.findAll();
    }

    @Override
    public Optional<PlanoAssinatura> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<PlanoAssinatura> buscarPorNome(String nome) {
        return repository.findByNomeIgnoreCase(nome);
    }

    @Override
    public PlanoAssinatura salvar(PlanoAssinatura plano) {
        return repository.save(plano);
    }
}
