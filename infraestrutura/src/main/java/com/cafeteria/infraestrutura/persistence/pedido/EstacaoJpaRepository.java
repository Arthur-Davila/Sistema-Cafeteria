package com.cafeteria.infraestrutura.persistence.pedido;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EstacaoJpaRepository extends JpaRepository<EstacaoJpa, UUID> {
}
