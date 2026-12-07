package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.cardapio.domain.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByNomeIgnoreCaseAndAtivoTrue(String nome);
    boolean existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(String nome, Long id);

    long countByCategoriaIdAndAtivoTrue(Long categoriaId);

    List<Produto> findByCategoriaIdAndAtivoTrue(Long categoriaId);
    List<Produto> findByAtivoTrue();

    // F15 RN3: Verifica se o insumo está presente em alguma ficha técnica
    @Query("SELECT COUNT(i) > 0 FROM Produto p JOIN p.fichaTecnica i WHERE i.insumoId = :insumoId")
    boolean existsInsumoEmFichaTecnica(@Param("insumoId") Long insumoId);
}