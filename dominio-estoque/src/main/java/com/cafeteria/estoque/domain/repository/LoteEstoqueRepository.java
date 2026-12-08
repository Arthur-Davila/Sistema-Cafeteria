package com.cafeteria.estoque.domain.repository;

import com.cafeteria.estoque.domain.model.LoteEstoque;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoteEstoqueRepository {
    boolean existePorCodigo(String codigoLote);

    Optional<LoteEstoque> buscarPorCodigo(String codigoLote);

    List<LoteEstoque> buscarPorCodigoInsumo(String codigoInsumo);

    List<LoteEstoque> buscarDisponiveisParaConsumo(String codigoInsumo, LocalDate hoje);

    List<LoteEstoque> buscarProximosDoVencimento(LocalDate hoje, LocalDate limite);

    void salvar(LoteEstoque lote);
}
