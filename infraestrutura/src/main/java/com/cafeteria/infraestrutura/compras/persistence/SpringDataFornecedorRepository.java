package com.cafeteria.infraestrutura.compras.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataFornecedorRepository extends JpaRepository<FornecedorEntity, String> {

    boolean existsByCnpj(String cnpj);

    @Query("""
            select f from FornecedorEntity f
            where :termo = ''
               or lower(f.razaoSocial) like lower(concat('%', :termo, '%'))
               or (:digitos <> '' and f.cnpj like concat('%', :digitos, '%'))
            order by f.razaoSocial
            """)
    List<FornecedorEntity> pesquisar(@Param("termo") String termo, @Param("digitos") String digitos);
}
