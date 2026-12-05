package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.aplicacao.compras.port.OrdemCompraRepository;
import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OrdemCompraRepositoryEmMemoria implements OrdemCompraRepository {

    private final Map<String, OrdemCompra> dados = new LinkedHashMap<>();

    @Override
    public Optional<OrdemCompra> buscarPorId(String id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<OrdemCompra> listar(StatusOrdemCompra status) {
        List<OrdemCompra> lista = new ArrayList<>(dados.values().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .toList());
        java.util.Collections.reverse(lista);
        return lista;
    }

    @Override
    public boolean existePorFornecedor(String fornecedorId) {
        return dados.values().stream().anyMatch(o -> o.getFornecedorId().equals(fornecedorId));
    }

    @Override
    public boolean existeRascunhoAutomaticoComInsumo(String codigoInsumo) {
        return dados.values().stream()
                .filter(o -> o.getStatus() == StatusOrdemCompra.RASCUNHO && o.getOrigem() == OrigemOrdemCompra.AUTOMATICA)
                .anyMatch(o -> o.getItens().stream().anyMatch(i -> i.getCodigoInsumo().equals(codigoInsumo)));
    }

    @Override
    public void salvar(OrdemCompra ordem) {
        dados.put(ordem.getId(), ordem);
    }
}
