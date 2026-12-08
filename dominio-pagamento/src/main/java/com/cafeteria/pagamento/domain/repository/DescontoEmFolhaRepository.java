package com.cafeteria.pagamento.domain.repository;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;

import java.util.List;
import java.util.Optional;

public interface DescontoEmFolhaRepository {

    DescontoEmFolha salvar(DescontoEmFolha desconto);

    Optional<DescontoEmFolha> buscarPorId(DescontoId id);

    /** O desconto do caixa que ainda vale (pendente ou aplicado). Um caixa só pode ter um. */
    Optional<DescontoEmFolha> buscarVigenteDoCaixa(CaixaId caixaId);

    List<DescontoEmFolha> listarDoOperador(FuncionarioId operadorId);

    List<DescontoEmFolha> listarTodos();
}
