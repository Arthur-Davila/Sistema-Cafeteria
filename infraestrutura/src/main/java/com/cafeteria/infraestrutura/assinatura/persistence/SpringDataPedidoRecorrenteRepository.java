package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.PedidoRecorrente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

interface SpringDataPedidoRecorrenteRepository extends JpaRepository<PedidoRecorrente, Long> {
    boolean existsByAssinaturaIdAndDataFaturamento(Long assinaturaId, LocalDate dataFaturamento);

    List<PedidoRecorrente> findAllByAssinaturaIdOrderByDataGeracaoDesc(Long assinaturaId);
}
