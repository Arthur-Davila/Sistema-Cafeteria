package com.cafeteria.infraestrutura.persistence.pedido;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SetorJpaRepository extends JpaRepository<SetorJpa, UUID> {

    Optional<SetorJpa> findByNomeIgnoreCase(String nome);
}
