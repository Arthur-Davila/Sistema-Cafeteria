package com.cafeteria.infraestrutura.acesso.persistence;

import com.cafeteria.acesso.domain.model.PerfilAcesso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataFuncionarioRepository extends JpaRepository<FuncionarioEntity, String> {

    boolean existsByPerfilAndAtivoTrue(PerfilAcesso perfil);

    List<FuncionarioEntity> findAllByOrderByNomeAsc();
}
