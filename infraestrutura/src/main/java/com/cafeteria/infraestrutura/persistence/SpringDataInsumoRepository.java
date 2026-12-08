package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.estoque.domain.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInsumoRepository extends JpaRepository<Insumo, Long> {
    boolean existsByNomeIgnoreCase(String nome);
}
