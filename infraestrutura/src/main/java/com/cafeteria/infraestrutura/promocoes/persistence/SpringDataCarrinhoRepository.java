package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.promocoes.domain.model.Carrinho;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataCarrinhoRepository extends JpaRepository<Carrinho, String> {
}
