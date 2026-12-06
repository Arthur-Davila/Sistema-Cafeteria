package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.StatusAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

interface SpringDataAssinaturaRepository extends JpaRepository<Assinatura, Long> {
    boolean existsByClienteAtivoId(String clienteId);

    List<Assinatura> findAllByStatusIn(Collection<StatusAssinatura> statuses);

    List<Assinatura> findAllByStatus(StatusAssinatura status);
}
