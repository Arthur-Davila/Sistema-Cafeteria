package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.promocoes.domain.model.Cupom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface SpringDataCupomRepository extends JpaRepository<Cupom, Long> {
    Optional<Cupom> findByCodigoIgnoreCase(String codigo);
}
