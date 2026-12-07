package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.repository.ReservaRepository;
import com.cafeteria.pedido.domain.model.StatusDaReserva;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class ReservaRepositoryJpa implements ReservaRepository {

    private final ReservaJpaRepository jpa;

    public ReservaRepositoryJpa(ReservaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ReservaDeEstoque salvar(ReservaDeEstoque reserva) {
        return jpa.save(ReservaJpa.de(reserva)).paraDominio();
    }

    @Override
    public List<ReservaDeEstoque> listarPorPedido(PedidoId pedidoId) {
        return jpa.findByPedidoId(pedidoId.valor()).stream().map(ReservaJpa::paraDominio).toList();
    }

    @Override
    public List<ReservaDeEstoque> listarAtivasPorProduto(ProdutoId produtoId, Instant agora) {
        // o prazo de 10 minutos é regra de domínio: filtramos aqui com estaAtiva() em vez de duplicar a regra em SQL
        return jpa.findByProdutoIdAndStatus(produtoId.valor(), StatusDaReserva.ATIVA).stream()
                .map(ReservaJpa::paraDominio)
                .filter(r -> r.estaAtiva(agora))
                .toList();
    }
}
