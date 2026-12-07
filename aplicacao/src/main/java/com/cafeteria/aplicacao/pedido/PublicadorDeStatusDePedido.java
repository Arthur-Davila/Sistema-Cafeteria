package com.cafeteria.aplicacao.pedido;

import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** O "sujeito" do padrão OBSERVER: avisa todos os observadores quando o status de um pedido muda. */
public class PublicadorDeStatusDePedido {

    private final List<ObservadorDePedido> observadores = new CopyOnWriteArrayList<>();

    public void adicionar(ObservadorDePedido observador) {
        observadores.add(observador);
    }

    public void publicar(Pedido pedido, StatusPedido statusAnterior) {
        if (pedido.status() == statusAnterior) {
            return;
        }
        for (ObservadorDePedido observador : observadores) {
            observador.aoMudarStatus(pedido, statusAnterior);
        }
    }
}
