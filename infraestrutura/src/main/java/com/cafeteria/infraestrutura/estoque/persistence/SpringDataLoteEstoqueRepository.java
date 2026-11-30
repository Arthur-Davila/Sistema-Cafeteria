package com.cafeteria.infraestrutura.estoque.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SpringDataLoteEstoqueRepository extends JpaRepository<LoteEstoqueEntity, String> {
    List<LoteEstoqueEntity> findAllByCodigoInsumo(String codigoInsumo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select lote
            from LoteEstoqueEntity lote
            where lote.codigoInsumo = :codigoInsumo
              and lote.quantidadeDisponivel > 0
              and lote.dataValidade >= :hoje
            order by lote.dataValidade, lote.dataEntrada, lote.codigoLote
            """)
    List<LoteEstoqueEntity> buscarDisponiveisParaConsumo(
            @Param("codigoInsumo") String codigoInsumo,
            @Param("hoje") LocalDate hoje);

    @Query("""
            select lote
            from LoteEstoqueEntity lote
            where lote.quantidadeDisponivel > 0
              and lote.dataValidade between :hoje and :limite
            order by lote.dataValidade, lote.dataEntrada, lote.codigoLote
            """)
    List<LoteEstoqueEntity> buscarProximosDoVencimento(
            @Param("hoje") LocalDate hoje,
            @Param("limite") LocalDate limite);
}
