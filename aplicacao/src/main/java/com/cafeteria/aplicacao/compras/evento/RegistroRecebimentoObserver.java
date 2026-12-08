package com.cafeteria.aplicacao.compras.evento;

import com.cafeteria.compras.domain.model.OrdemCompraRecebida;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/**
 * Segundo observador do mesmo evento: registra no log quem recebeu o que.
 * Mostra que novos interessados entram sem mexer em Compras.
 */
@Component
public class RegistroRecebimentoObserver implements OrdemCompraRecebidaObserver {

    private static final Logger LOG = Logger.getLogger(RegistroRecebimentoObserver.class.getName());

    @Override
    public void aoReceber(OrdemCompraRecebida evento) {
        LOG.info(() -> String.format("Ordem %s recebida por %s em %s: %d item(ns) deram entrada no estoque",
                evento.ordemId(), evento.recebidaPor(), evento.dataRecebimento(), evento.itens().size()));
    }
}
