package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Reserva temporária de estoque (RN2 do F04): ao entrar no carrinho, o item fica reservado por 10 minutos,
 * evitando vender duas vezes o mesmo último item (overselling).
 */
public class ReservaDeEstoque {

    public static final Duration VALIDADE = Duration.ofMinutes(10);

    private final ReservaId id;
    private final PedidoId pedidoId;
    private final ProdutoId produtoId;
    private final int quantidade;
    private final Instant criadaEm;
    private final Instant expiraEm;
    private StatusDaReserva status;

    private ReservaDeEstoque(ReservaId id, PedidoId pedidoId, ProdutoId produtoId, int quantidade, Instant criadaEm,
                             Instant expiraEm, StatusDaReserva status) {
        this.id = Objects.requireNonNull(id);
        this.pedidoId = Objects.requireNonNull(pedidoId);
        this.produtoId = Objects.requireNonNull(produtoId);
        if (quantidade < 1) {
            throw new RegraDeNegocioException("A quantidade reservada deve ser de pelo menos 1.");
        }
        this.quantidade = quantidade;
        this.criadaEm = Objects.requireNonNull(criadaEm);
        this.expiraEm = Objects.requireNonNull(expiraEm);
        this.status = Objects.requireNonNull(status);
    }

    public static ReservaDeEstoque criar(PedidoId pedidoId, ProdutoId produtoId, int quantidade, Instant agora) {
        return new ReservaDeEstoque(ReservaId.novo(), pedidoId, produtoId, quantidade, agora,
                agora.plus(VALIDADE), StatusDaReserva.ATIVA);
    }

    public static ReservaDeEstoque reconstituir(ReservaId id, PedidoId pedidoId, ProdutoId produtoId, int quantidade,
                                                Instant criadaEm, Instant expiraEm, StatusDaReserva status) {
        return new ReservaDeEstoque(id, pedidoId, produtoId, quantidade, criadaEm, expiraEm, status);
    }

    /** Ativa e ainda dentro do prazo de 10 minutos. */
    public boolean estaAtiva(Instant agora) {
        return status == StatusDaReserva.ATIVA && agora.isBefore(expiraEm);
    }

    public void consumir(Instant agora) {
        if (!estaAtiva(agora)) {
            throw new RegraDeNegocioException("A reserva expirou ou já foi utilizada.");
        }
        status = StatusDaReserva.CONSUMIDA;
    }

    public void liberar() {
        if (status == StatusDaReserva.ATIVA) {
            status = StatusDaReserva.LIBERADA;
        }
    }

    public ReservaId id() { return id; }
    public PedidoId pedidoId() { return pedidoId; }
    public ProdutoId produtoId() { return produtoId; }
    public int quantidade() { return quantidade; }
    public Instant criadaEm() { return criadaEm; }
    public Instant expiraEm() { return expiraEm; }
    public StatusDaReserva status() { return status; }
}
