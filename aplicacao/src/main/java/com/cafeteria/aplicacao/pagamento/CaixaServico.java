package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Casos de uso do caixa (F06, RN3). A restrição "só o gerente justifica a quebra" é de AUTORIZAÇÃO e deve
 * ser aplicada na borda (ex.: Proxy de controle de acesso na camada web), não aqui.
 */
@Transactional
public class CaixaServico {

    private final CaixaRepository caixas;
    private final Clock relogio;

    public CaixaServico(CaixaRepository caixas, Clock relogio) {
        this.caixas = caixas;
        this.relogio = relogio;
    }

    public Caixa abrir(FuncionarioId operador, Dinheiro valorInicial) {
        if (caixas.buscarAbertoDoOperador(operador).isPresent()) {
            throw new RegraDeNegocioException("O operador já possui um caixa aberto.");
        }
        return caixas.salvar(Caixa.abrir(operador, valorInicial, agora()));
    }

    public Caixa registrarEntradaEmDinheiro(CaixaId caixaId, PedidoId pedidoId, Dinheiro valor) {
        Caixa caixa = buscar(caixaId);
        caixa.registrarEntradaEmDinheiro(pedidoId, valor, agora());
        return caixas.salvar(caixa);
    }

    /** Retira dinheiro da gaveta para o cofre durante o turno. */
    public Caixa registrarSangria(CaixaId caixaId, FuncionarioId responsavel, Dinheiro valor, String motivo) {
        Caixa caixa = buscar(caixaId);
        caixa.registrarSangria(valor, motivo, responsavel, agora());
        return caixas.salvar(caixa);
    }

    /** Coloca dinheiro na gaveta durante o turno (por exemplo, troco). */
    public Caixa registrarSuprimento(CaixaId caixaId, FuncionarioId responsavel, Dinheiro valor, String motivo) {
        Caixa caixa = buscar(caixaId);
        caixa.registrarSuprimento(valor, motivo, responsavel, agora());
        return caixas.salvar(caixa);
    }

    public Caixa fechar(CaixaId caixaId, Dinheiro valorContadoNaGaveta) {
        Caixa caixa = buscar(caixaId);
        caixa.fechar(valorContadoNaGaveta, agora());
        return caixas.salvar(caixa);
    }

    public Caixa justificarQuebra(CaixaId caixaId, FuncionarioId gerente, String justificativa) {
        Caixa caixa = buscar(caixaId);
        caixa.justificarQuebra(gerente, justificativa);
        return caixas.salvar(caixa);
    }

    /** Caixas fechados com quebra (pendente ou justificada), para o gerente decidir o que fazer. */
    @Transactional(readOnly = true)
    public List<Caixa> listarComQuebra() {
        return caixas.listarTodos().stream().filter(c -> c.quebra().isPresent()).toList();
    }

    public Optional<Caixa> buscarAbertoDoOperador(FuncionarioId operador) {
        return caixas.buscarAbertoDoOperador(operador);
    }

    public Caixa buscar(CaixaId id) {
        return caixas.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caixa não encontrado: " + id));
    }

    private Instant agora() {
        return Instant.now(relogio);
    }
}
