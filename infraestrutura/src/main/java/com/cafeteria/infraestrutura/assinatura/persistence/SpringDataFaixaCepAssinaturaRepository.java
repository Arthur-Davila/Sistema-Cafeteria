package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataFaixaCepAssinaturaRepository extends JpaRepository<FaixaCepAssinatura, Long> {
}
