package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.pedido.domain.model.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PedidoJpaRepository extends JpaRepository<PedidoJpa, UUID> {

    List<PedidoJpa> findByStatus(StatusPedido status);

    List<PedidoJpa> findByStatusAndEmFilaDeEsperaTrue(StatusPedido status);
}
