package com.cafeteria.aplicacao.pedido;

import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

/** Observador que avisa o cliente a cada mudança de status. */
public class NotificadorDeStatus implements ObservadorDePedido {

    private final PortaDeNotificacao notificacao;

    public NotificadorDeStatus(PortaDeNotificacao notificacao) {
        this.notificacao = notificacao;
    }

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior) {
        notificacao.statusAlterado(pedido, statusAnterior);
    }
}
