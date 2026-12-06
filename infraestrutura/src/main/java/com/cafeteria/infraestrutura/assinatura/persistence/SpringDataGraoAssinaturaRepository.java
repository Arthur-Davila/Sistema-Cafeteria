package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataGraoAssinaturaRepository extends JpaRepository<GraoAssinatura, Long> {
    List<GraoAssinatura> findAllByTorraAndEstoqueUnidadesGreaterThanAndAtivoTrueOrderByNomeAsc(
            TorraCafe torra, int estoqueMinimo);
}
