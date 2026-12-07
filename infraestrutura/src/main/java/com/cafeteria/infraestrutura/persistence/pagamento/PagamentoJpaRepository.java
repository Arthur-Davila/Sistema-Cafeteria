package com.cafeteria.infraestrutura.persistence.pagamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PagamentoJpaRepository extends JpaRepository<PagamentoJpa, UUID> {

    Optional<PagamentoJpa> findByPedidoId(UUID pedidoId);
}
