package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.TentativaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataTentativaPagamentoRepository extends JpaRepository<TentativaPagamento, Long> {
    List<TentativaPagamento> findAllByAssinaturaIdOrderByDataTentativaDesc(Long assinaturaId);
}
