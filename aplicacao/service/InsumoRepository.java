package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.estoque.domain.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    boolean existsByNome(String nome);
}