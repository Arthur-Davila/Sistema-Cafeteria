package com.cafeteria.aplicacao.compras.evento;

import com.cafeteria.compras.domain.model.OrdemCompraRecebida;

/**
 * Padrao Observer - o observador.
 *
 * <p>Quem precisa reagir ao recebimento de uma compra implementa esta interface.
 * Compras nao conhece quem esta ouvindo; so avisa.</p>
 */
public interface OrdemCompraRecebidaObserver {

    void aoReceber(OrdemCompraRecebida evento);
}
