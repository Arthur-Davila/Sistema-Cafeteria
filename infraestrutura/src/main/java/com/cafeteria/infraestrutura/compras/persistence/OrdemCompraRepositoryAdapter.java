package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.aplicacao.compras.port.OrdemCompraRepository;
import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrdemCompraRepositoryAdapter implements OrdemCompraRepository {

    private final SpringDataOrdemCompraRepository repository;

    public OrdemCompraRepositoryAdapter(SpringDataOrdemCompraRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<OrdemCompra> buscarPorId(String id) {
        return repository.findById(id).map(OrdemCompraEntity::paraDominio);
    }

    @Override
    public List<OrdemCompra> listar(StatusOrdemCompra status) {
        List<OrdemCompraEntity> entidades = status == null
                ? repository.findAllByOrderByCriadaEmDesc()
                : repository.findAllByStatusOrderByCriadaEmDesc(status);
        return entidades.stream().map(OrdemCompraEntity::paraDominio).toList();
    }

    @Override
    public boolean existePorFornecedor(String fornecedorId) {
        return repository.existsByFornecedorId(fornecedorId);
    }

    @Override
    public boolean existeRascunhoAutomaticoComInsumo(String codigoInsumo) {
        return repository.existeComInsumo(StatusOrdemCompra.RASCUNHO, OrigemOrdemCompra.AUTOMATICA, codigoInsumo);
    }

    @Override
    public void salvar(OrdemCompra ordem) {
        OrdemCompraEntity entidade = repository.findById(ordem.getId())
                .orElseGet(() -> OrdemCompraEntity.de(ordem));
        entidade.atualizar(ordem);
        repository.save(entidade);
    }
}
