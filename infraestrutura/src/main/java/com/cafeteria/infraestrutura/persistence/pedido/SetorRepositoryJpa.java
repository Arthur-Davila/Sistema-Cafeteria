package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pedido.domain.repository.SetorRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SetorRepositoryJpa implements SetorRepository {

    private final SetorJpaRepository jpa;

    public SetorRepositoryJpa(SetorJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public SetorDeProducao salvar(SetorDeProducao setor) {
        return jpa.save(SetorJpa.de(setor)).paraDominio();
    }

    @Override
    public Optional<SetorDeProducao> buscarPorId(SetorId id) {
        return jpa.findById(id.valor()).map(SetorJpa::paraDominio);
    }

    @Override
    public Optional<SetorDeProducao> buscarPorNome(String nome) {
        return jpa.findByNomeIgnoreCase(nome.trim()).map(SetorJpa::paraDominio);
    }

    @Override
    public List<SetorDeProducao> listarTodos() {
        return jpa.findAll().stream().map(SetorJpa::paraDominio).toList();
    }
}
