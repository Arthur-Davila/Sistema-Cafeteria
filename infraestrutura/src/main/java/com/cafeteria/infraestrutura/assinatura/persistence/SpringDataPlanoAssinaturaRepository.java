package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface SpringDataPlanoAssinaturaRepository extends JpaRepository<PlanoAssinatura, Long> {
    Optional<PlanoAssinatura> findByNomeIgnoreCase(String nome);
}
