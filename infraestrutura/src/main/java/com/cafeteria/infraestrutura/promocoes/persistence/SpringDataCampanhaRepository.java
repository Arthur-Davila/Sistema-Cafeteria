package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.promocoes.domain.model.Campanha;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataCampanhaRepository extends JpaRepository<Campanha, Long> {
}
