package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.repository.DescontoEmFolhaRepository;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * F06 (RN5): o gerente decide descontar da folha do operador a falta apurada no fechamento do caixa. As regras estão em
 * {@link DescontoEmFolha}; aqui ficam a busca do caixa, a garantia de um desconto por quebra e a persistência.
 * Como nos outros casos de uso, "só o gerente pode" é autorização da borda (ainda sem login: usuário de demonstração).
 */
@Transactional
public class DescontoEmFolhaServico {

    private final DescontoEmFolhaRepository descontos;
    private final CaixaRepository caixas;
    private final Clock relogio;

    public DescontoEmFolhaServico(DescontoEmFolhaRepository descontos, CaixaRepository caixas, Clock relogio) {
        this.descontos = descontos;
        this.caixas = caixas;
        this.relogio = relogio;
    }

    public DescontoEmFolha descontarQuebra(CaixaId caixaId, FuncionarioId gerente, Dinheiro valor, String motivo) {
        Caixa caixa = caixas.buscarPorId(caixaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caixa não encontrado: " + caixaId));
        if (descontos.buscarVigenteDoCaixa(caixaId).isPresent()) {
            throw new RegraDeNegocioException("Esta quebra de caixa já tem um desconto em folha. "
                    + "Cancele o desconto atual se quiser decidir de novo.");
        }
        return descontos.salvar(DescontoEmFolha.registrar(caixa, valor, gerente, motivo, agora()));
    }

    public DescontoEmFolha aplicar(DescontoId id) {
        DescontoEmFolha desconto = buscar(id);
        desconto.aplicar(agora());
        return descontos.salvar(desconto);
    }

    public DescontoEmFolha cancelar(DescontoId id, FuncionarioId gerente, String motivo) {
        DescontoEmFolha desconto = buscar(id);
        desconto.cancelar(gerente, motivo, agora());
        return descontos.salvar(desconto);
    }

    @Transactional(readOnly = true)
    public DescontoEmFolha buscar(DescontoId id) {
        return descontos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Desconto não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<DescontoEmFolha> listarTodos() {
        return descontos.listarTodos();
    }

    @Transactional(readOnly = true)
    public List<DescontoEmFolha> listarDoOperador(FuncionarioId operador) {
        return descontos.listarDoOperador(operador);
    }

    /** Descontos criados no período [de, ate). */
    @Transactional(readOnly = true)
    public List<DescontoEmFolha> listarDoPeriodo(Instant de, Instant ate) {
        if (de == null || ate == null || !de.isBefore(ate)) {
            throw new RegraDeNegocioException("O período é inválido: o início deve ser anterior ao fim.");
        }
        return descontos.listarTodos().stream()
                .filter(d -> !d.criadoEm().isBefore(de) && d.criadoEm().isBefore(ate))
                .toList();
    }

    private Instant agora() {
        return Instant.now(relogio);
    }
}
