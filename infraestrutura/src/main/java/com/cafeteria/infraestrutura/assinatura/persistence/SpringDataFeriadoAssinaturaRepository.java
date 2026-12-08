package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

interface SpringDataFeriadoAssinaturaRepository extends JpaRepository<FeriadoAssinatura, Long> {
    boolean existsByData(LocalDate data);
}
