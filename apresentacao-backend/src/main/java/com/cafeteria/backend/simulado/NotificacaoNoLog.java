package com.cafeteria.backend.simulado;

import com.cafeteria.aplicacao.pedido.PortaDeNotificacao;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

/** Notificação "de mentira": escreve no log. A versão final deve avisar o app/painel (ex.: Vaadin Push). */
public class NotificacaoNoLog implements PortaDeNotificacao {

    private static final System.Logger LOG = System.getLogger("notificacao");

    @Override
    public void statusAlterado(Pedido pedido, StatusPedido anterior) {
        LOG.log(System.Logger.Level.INFO, "Pedido {0}: {1} -> {2}", pedido.id(), anterior, pedido.status());
    }

    @Override
    public void novoPrazo(Pedido pedido, int minutos) {
        LOG.log(System.Logger.Level.INFO, "Pedido {0} na fila de espera. Novo prazo: {1} min", pedido.id(), minutos);
    }

    @Override
    public void itemIndisponivel(Pedido pedido, String nomeProduto) {
        LOG.log(System.Logger.Level.INFO, "Pedido {0}: item indisponível: {1}", pedido.id(), nomeProduto);
    }
}
