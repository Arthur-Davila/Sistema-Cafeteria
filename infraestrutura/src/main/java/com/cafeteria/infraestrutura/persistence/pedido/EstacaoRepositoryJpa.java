package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EstacaoRepositoryJpa implements EstacaoRepository {

    private final EstacaoJpaRepository jpa;

    public EstacaoRepositoryJpa(EstacaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public EstacaoDeProducao salvar(EstacaoDeProducao estacao) {
        return jpa.save(EstacaoJpa.de(estacao)).paraDominio();
    }

    @Override
    public Optional<EstacaoDeProducao> buscarPorId(EstacaoId id) {
        return jpa.findById(id.valor()).map(EstacaoJpa::paraDominio);
    }

    @Override
    public List<EstacaoDeProducao> listarTodas() {
        return jpa.findAll().stream().map(EstacaoJpa::paraDominio).toList();
    }
}
