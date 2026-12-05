package com.cafeteria.aplicacao.compras.evento;

import com.cafeteria.compras.domain.model.OrdemCompraRecebida;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Padrao Observer - o sujeito (publicador).
 *
 * <p>Guarda a lista de observadores e avisa todos quando uma ordem e recebida.
 * O Spring entrega aqui todos os beans que implementam {@link OrdemCompraRecebidaObserver};
 * nos testes, os observadores sao registrados a mao.</p>
 */
@Component
public class PublicadorOrdemCompraRecebida {

    private final List<OrdemCompraRecebidaObserver> observadores = new ArrayList<>();

    public PublicadorOrdemCompraRecebida(List<OrdemCompraRecebidaObserver> observadores) {
        if (observadores != null) {
            observadores.forEach(this::registrar);
        }
    }

    public final void registrar(OrdemCompraRecebidaObserver observador) {
        observadores.add(Objects.requireNonNull(observador, "observador"));
    }

    public void remover(OrdemCompraRecebidaObserver observador) {
        observadores.remove(observador);
    }

    public void notificar(OrdemCompraRecebida evento) {
        for (OrdemCompraRecebidaObserver observador : List.copyOf(observadores)) {
            observador.aoReceber(evento);
        }
    }

    public int quantidadeObservadores() {
        return observadores.size();
    }
}
