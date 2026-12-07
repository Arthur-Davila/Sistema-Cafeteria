package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.pagamento.domain.model.StatusDoCaixa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CaixaJpaRepository extends JpaRepository<CaixaJpa, UUID> {

    Optional<CaixaJpa> findFirstByOperadorIdAndStatus(UUID operadorId, StatusDoCaixa status);
}
