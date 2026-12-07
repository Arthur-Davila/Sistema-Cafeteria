package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.pedido.domain.model.StatusDaReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReservaJpaRepository extends JpaRepository<ReservaJpa, UUID> {

    List<ReservaJpa> findByPedidoId(UUID pedidoId);

    List<ReservaJpa> findByProdutoIdAndStatus(UUID produtoId, StatusDaReserva status);
}
