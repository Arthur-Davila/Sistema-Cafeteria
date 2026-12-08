package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pedido.domain.repository.ProdutoSetorRepository;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class ProdutoSetorRepositoryJpa implements ProdutoSetorRepository {

    private final ProdutoSetorJpaRepository jpa;

    public ProdutoSetorRepositoryJpa(ProdutoSetorJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void vincular(ProdutoId produtoId, SetorId setorId) {
        jpa.save(new ProdutoSetorJpa(produtoId.valor(), setorId.valor()));
    }

    @Override
    public Optional<SetorId> setorDo(ProdutoId produtoId) {
        return jpa.findById(produtoId.valor()).map(v -> new SetorId(v.getSetorId()));
    }

    @Override
    public Map<ProdutoId, SetorId> todos() {
        Map<ProdutoId, SetorId> mapa = new LinkedHashMap<>();
        jpa.findAll().forEach(v -> mapa.put(new ProdutoId(v.getProdutoId()), new SetorId(v.getSetorId())));
        return mapa;
    }
}
