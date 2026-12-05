package com.cafeteria.aplicacao.compras.port;

import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;

import java.util.List;
import java.util.Optional;

public interface OrdemCompraRepository {

    Optional<OrdemCompra> buscarPorId(String id);

    /** Status nulo traz todas, das mais novas para as mais antigas. */
    List<OrdemCompra> listar(StatusOrdemCompra status);

    boolean existePorFornecedor(String fornecedorId);

    /** Evita dois rascunhos automaticos para o mesmo insumo enquanto o primeiro nao for tratado. */
    boolean existeRascunhoAutomaticoComInsumo(String codigoInsumo);

    void salvar(OrdemCompra ordem);
}
