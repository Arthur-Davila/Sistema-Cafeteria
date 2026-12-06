package com.cafeteria.aplicacao.pedido;

import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

/** Padrão OBSERVER: quem quiser reagir a mudanças de status (painel, fidelidade, estoque) implementa isto. */
public interface ObservadorDePedido {

    void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior);
}
