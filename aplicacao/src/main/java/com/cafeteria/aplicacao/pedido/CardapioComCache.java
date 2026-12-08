package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.ProdutoId;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Padrão PROXY (de cache): está no lugar da {@link PortaDeCardapio} real (F12, de outro integrante) e evita ir ao
 * cardápio a cada item adicionado ao pedido. O cliente (PedidoServico) não sabe que fala com um intermediário.
 * O dado fica guardado por um tempo curto; depois disso o proxy consulta o cardápio real de novo.
 */
public class CardapioComCache implements PortaDeCardapio {

    private record Entrada(Optional<ProdutoDoCardapio> produto, Instant expiraEm) {
    }

    private final PortaDeCardapio real;
    private final Duration validade;
    private final Clock relogio;
    private final Map<ProdutoId, Entrada> cache = new ConcurrentHashMap<>();

    public CardapioComCache(PortaDeCardapio real, Duration validade, Clock relogio) {
        this.real = real;
        this.validade = validade;
        this.relogio = relogio;
    }

    @Override
    public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
        Instant agora = Instant.now(relogio);
        Entrada guardada = cache.get(id);
        if (guardada != null && agora.isBefore(guardada.expiraEm())) {
            return guardada.produto();
        }
        Optional<ProdutoDoCardapio> atual = real.buscar(id);
        cache.put(id, new Entrada(atual, agora.plus(validade)));
        return atual;
    }

    @Override
    public List<ProdutoDoCardapio> listarAtivos() {
        return real.listarAtivos();   // a listagem completa não é guardada: muda mais e é pouco consultada
    }

    /** Descarta o que está guardado (por exemplo, quando o cardápio muda). */
    public void invalidar() {
        cache.clear();
    }
}
