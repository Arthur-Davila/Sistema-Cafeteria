package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataOrdemCompraRepository extends JpaRepository<OrdemCompraEntity, String> {

    List<OrdemCompraEntity> findAllByOrderByCriadaEmDesc();

    List<OrdemCompraEntity> findAllByStatusOrderByCriadaEmDesc(StatusOrdemCompra status);

    boolean existsByFornecedorId(String fornecedorId);

    @Query("""
            select case when count(o) > 0 then true else false end
            from OrdemCompraEntity o join o.itens i
            where o.status = :status and o.origem = :origem and i.codigoInsumo = :codigoInsumo
            """)
    boolean existeComInsumo(@Param("status") StatusOrdemCompra status,
                            @Param("origem") OrigemOrdemCompra origem,
                            @Param("codigoInsumo") String codigoInsumo);
}
