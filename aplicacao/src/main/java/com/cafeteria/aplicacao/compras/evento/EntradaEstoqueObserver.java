package com.cafeteria.aplicacao.compras.evento;

import com.cafeteria.aplicacao.estoque.service.EstoqueService;
import com.cafeteria.compras.domain.model.OrdemCompraRecebida;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * F10 RN1 - Recebimento de compra com entrada automatica no estoque.
 *
 * <p>Observador que traduz o evento de Compras para o contexto de Estoque: cada item recebido
 * vira um lote novo, com a validade da nota fiscal, pelo {@link EstoqueService} do integrante 2
 * (que ja aplica as regras de lote e FEFO).</p>
 */
@Component
public class EntradaEstoqueObserver implements OrdemCompraRecebidaObserver {

    private final EstoqueService estoque;

    public EntradaEstoqueObserver(EstoqueService estoque) {
        this.estoque = Objects.requireNonNull(estoque, "estoque");
    }

    @Override
    public void aoReceber(OrdemCompraRecebida evento) {
        for (OrdemCompraRecebida.ItemRecebido item : evento.itens()) {
            estoque.receberLote(
                    item.codigoLote(),
                    item.codigoInsumo(),
                    item.nomeInsumo(),
                    UnidadeMedida.valueOf(item.unidadeMedida()),
                    item.quantidade(),
                    evento.dataRecebimento(),
                    item.dataValidade(),
                    null,
                    evento.fornecedorId(),
                    evento.recebidaPor());
        }
    }
}
