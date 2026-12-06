package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;

import java.time.Instant;
import java.util.Collection;

/**
 * Serviço de domínio da reserva de estoque (RN2 do F04).
 * Disponível = estoque físico menos as reservas ativas de OUTROS pedidos.
 */
public final class PoliticaDeReserva {

    public int disponivel(int estoqueFisico, Collection<ReservaDeEstoque> reservasDoProduto,
                          PedidoId pedidoSolicitante, Instant agora) {
        int reservadoPorOutros = reservasDoProduto.stream()
                .filter(r -> r.estaAtiva(agora))
                .filter(r -> !r.pedidoId().equals(pedidoSolicitante))
                .mapToInt(ReservaDeEstoque::quantidade)
                .sum();
        return estoqueFisico - reservadoPorOutros;
    }

    /** Cria a reserva ou lança EstoqueIndisponivelException se não houver quantidade suficiente. */
    public ReservaDeEstoque reservar(PedidoId pedidoId, ProdutoId produtoId, int quantidade, int estoqueFisico,
                                     Collection<ReservaDeEstoque> reservasDoProduto, Instant agora) {
        int disponivel = disponivel(estoqueFisico, reservasDoProduto, pedidoId, agora);
        if (quantidade > disponivel) {
            throw new EstoqueIndisponivelException(
                    "Estoque insuficiente: disponível " + Math.max(disponivel, 0) + ", solicitado " + quantidade + ".");
        }
        return ReservaDeEstoque.criar(pedidoId, produtoId, quantidade, agora);
    }
}
