package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.assinatura.domain.model.NotificacaoAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataNotificacaoAssinaturaRepository extends JpaRepository<NotificacaoAssinatura, Long> {
    List<NotificacaoAssinatura> findAllByStatusOrderByCriadaEmAsc(String status);
}
