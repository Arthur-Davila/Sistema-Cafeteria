package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DescontoEmFolhaJpaRepository extends JpaRepository<DescontoEmFolhaJpa, UUID> {

    Optional<DescontoEmFolhaJpa> findFirstByCaixaIdAndStatusNot(UUID caixaId, StatusDoDesconto status);

    List<DescontoEmFolhaJpa> findByOperadorId(UUID operadorId);
}
