package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.FaixaCepAssinaturaRepository;
import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FaixaCepAssinaturaRepositoryAdapter implements FaixaCepAssinaturaRepository {
    private final SpringDataFaixaCepAssinaturaRepository repository;

    public FaixaCepAssinaturaRepositoryAdapter(SpringDataFaixaCepAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<FaixaCepAssinatura> listar() {
        return repository.findAll();
    }

    @Override
    public Optional<FaixaCepAssinatura> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public FaixaCepAssinatura salvar(FaixaCepAssinatura faixa) {
        return repository.save(faixa);
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
