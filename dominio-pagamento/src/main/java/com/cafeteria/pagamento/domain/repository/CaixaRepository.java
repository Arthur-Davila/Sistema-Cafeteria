package com.cafeteria.pagamento.domain.repository;

import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;

import com.cafeteria.compartilhado.domain.FuncionarioId;

import java.util.List;
import java.util.Optional;

public interface CaixaRepository {

    Caixa salvar(Caixa caixa);

    Optional<Caixa> buscarPorId(CaixaId id);

    Optional<Caixa> buscarAbertoDoOperador(FuncionarioId operadorId);

    /** F06.7: base das consultas do gerente por período. */
    List<Caixa> listarTodos();
}
