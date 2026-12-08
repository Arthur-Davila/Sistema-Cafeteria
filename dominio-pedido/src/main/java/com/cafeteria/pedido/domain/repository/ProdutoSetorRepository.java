package com.cafeteria.pedido.domain.repository;

import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.SetorId;

import java.util.Map;
import java.util.Optional;

/** Vínculo "este produto é produzido por este setor" (F04.4). Um produto tem no máximo um setor. */
public interface ProdutoSetorRepository {

    /** Cria o vínculo ou troca o setor do produto. */
    void vincular(ProdutoId produtoId, SetorId setorId);

    Optional<SetorId> setorDo(ProdutoId produtoId);

    Map<ProdutoId, SetorId> todos();
}
