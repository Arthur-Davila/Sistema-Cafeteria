package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.promocoes.domain.model.CupomUso;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataCupomUsoRepository extends JpaRepository<CupomUso, Long> {
    boolean existsByCupomIdAndCpf(Long cupomId, String cpf);
}
