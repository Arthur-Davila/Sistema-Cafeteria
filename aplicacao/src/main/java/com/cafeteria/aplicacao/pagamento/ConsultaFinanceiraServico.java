package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.MovimentoDeCaixa;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.model.Transacao;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;

import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * F06.7: o gerente consulta transações e movimentações de caixa de um período [de, ate).
 * Somente leitura; a restrição "só gerente" é de autorização e fica na borda (web).
 */
@Transactional(readOnly = true)
public class ConsultaFinanceiraServico {

    /** Uma movimentação de dinheiro em um caixa, já com a identificação do caixa. */
    public record MovimentacaoDeCaixa(String caixaId, String operadorId, MovimentoDeCaixa movimento) {
    }

    private final PagamentoRepository pagamentos;
    private final CaixaRepository caixas;

    public ConsultaFinanceiraServico(PagamentoRepository pagamentos, CaixaRepository caixas) {
        this.pagamentos = pagamentos;
        this.caixas = caixas;
    }

    public List<Transacao> transacoesDoPeriodo(Instant de, Instant ate) {
        validar(de, ate);
        return pagamentos.listarTodos().stream()
                .map(Pagamento::transacoes)
                .flatMap(List::stream)
                .filter(t -> dentro(t.criadaEm(), de, ate))
                .sorted((a, b) -> a.criadaEm().compareTo(b.criadaEm()))
                .toList();
    }

    public List<MovimentacaoDeCaixa> movimentacoesDeCaixaDoPeriodo(Instant de, Instant ate) {
        validar(de, ate);
        return caixas.listarTodos().stream()
                .flatMap(c -> c.movimentos().stream()
                        .map(m -> new MovimentacaoDeCaixa(c.id().toString(), c.operadorId().toString(), m)))
                .filter(m -> dentro(m.movimento().em(), de, ate))
                .sorted((a, b) -> a.movimento().em().compareTo(b.movimento().em()))
                .toList();
    }

    private static boolean dentro(Instant momento, Instant de, Instant ate) {
        return !momento.isBefore(de) && momento.isBefore(ate);
    }

    private static void validar(Instant de, Instant ate) {
        if (de == null || ate == null || !de.isBefore(ate)) {
            throw new RegraDeNegocioException("Informe um período válido: o início deve ser anterior ao fim.");
        }
    }
}
