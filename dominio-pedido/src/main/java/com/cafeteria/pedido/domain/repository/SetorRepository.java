package com.cafeteria.pedido.domain.repository;

import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;

import java.util.List;
import java.util.Optional;

public interface SetorRepository {

    SetorDeProducao salvar(SetorDeProducao setor);

    Optional<SetorDeProducao> buscarPorId(SetorId id);

    /** Busca ignorando maiúsculas e minúsculas (não pode haver dois setores com o mesmo nome). */
    Optional<SetorDeProducao> buscarPorNome(String nome);

    List<SetorDeProducao> listarTodos();
}
