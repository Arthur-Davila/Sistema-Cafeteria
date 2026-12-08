package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.cardapio.domain.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);
}
