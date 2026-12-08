package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.cardapio.domain.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByNomeIgnoreCaseAndAtivoTrue(String nome);

    boolean existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(String nome, Long id);

    long countByCategoriaId(Long categoriaId);

    long countByCategoriaIdAndAtivoTrue(Long categoriaId);

    List<Produto> findByCategoriaIdAndAtivoTrue(Long categoriaId);

    List<Produto> findByAtivoTrue();

    @Query("SELECT COUNT(i) > 0 FROM Produto p JOIN p.fichaTecnica i WHERE i.insumoId = :insumoId")
    boolean existsInsumoEmFichaTecnica(@Param("insumoId") Long insumoId);
}