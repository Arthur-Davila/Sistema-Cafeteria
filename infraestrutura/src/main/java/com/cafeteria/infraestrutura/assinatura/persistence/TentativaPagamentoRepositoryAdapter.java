package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.TentativaPagamentoRepository;
import com.cafeteria.assinatura.domain.model.TentativaPagamento;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TentativaPagamentoRepositoryAdapter implements TentativaPagamentoRepository {
    private final SpringDataTentativaPagamentoRepository repository;

    public TentativaPagamentoRepositoryAdapter(SpringDataTentativaPagamentoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<TentativaPagamento> listarPorAssinatura(Long assinaturaId) {
        return repository.findAllByAssinaturaIdOrderByDataTentativaDesc(assinaturaId);
    }

    @Override
    public TentativaPagamento salvar(TentativaPagamento tentativa) {
        return repository.save(tentativa);
    }
}
