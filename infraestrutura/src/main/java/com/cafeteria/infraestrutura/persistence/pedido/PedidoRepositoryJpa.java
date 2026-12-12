package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.repository.PedidoRepository;
import com.cafeteria.pedido.domain.model.StatusPedido;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador: implementa a interface do DOMÍNIO usando Spring Data JPA. */
@Repository
public class PedidoRepositoryJpa implements PedidoRepository {

    private final PedidoJpaRepository jpa;

    public PedidoRepositoryJpa(PedidoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Pedido salvar(Pedido pedido) {
        return jpa.save(PedidoJpa.de(pedido)).paraDominio();
    }

    @Override
    public Optional<Pedido> buscarPorId(PedidoId id) {
        return jpa.findById(id.valor()).map(PedidoJpa::paraDominio);
    }

    @Override
    public List<Pedido> listarPorStatus(StatusPedido status) {
        return jpa.findByStatus(status).stream().map(PedidoJpa::paraDominio).toList();
    }

    @Override
    public List<Pedido> listarEmFilaDeEspera() {
        return jpa.findByStatusAndEmFilaDeEsperaTrue(StatusPedido.RECEBIDO)
                .stream()
                .map(PedidoJpa::paraDominio)
                .toList();
    }
}
