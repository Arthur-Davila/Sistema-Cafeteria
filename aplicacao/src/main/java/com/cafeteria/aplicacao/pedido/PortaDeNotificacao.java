package com.cafeteria.aplicacao.pedido;

import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

/** Avisos ao cliente (app/painel). A implementação real é da camada web (ex.: Vaadin Push). */
public interface PortaDeNotificacao {

    void statusAlterado(Pedido pedido, StatusPedido anterior);

    void novoPrazo(Pedido pedido, int minutos);

    void itemIndisponivel(Pedido pedido, String nomeProduto);
}
