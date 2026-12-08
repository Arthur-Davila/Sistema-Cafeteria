package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;
import com.cafeteria.pagamento.domain.model.Transacao;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Casos de uso do F06 (pagamento): split (RN1), idempotência (RN2) e estorno (RN4).
 * A gateway/carteira só é chamada depois de conferir a chave de idempotência.
 */
@Transactional
public class PagamentoServico {

    private final PagamentoRepository pagamentos;
    private final Map<FormaDePagamento, EstrategiaDePagamento> estrategias = new EnumMap<>(FormaDePagamento.class);
    private final CaixaServico caixa;
    private final Clock relogio;

    public PagamentoServico(PagamentoRepository pagamentos, List<EstrategiaDePagamento> estrategias,
                            CaixaServico caixa, Clock relogio) {
        this.pagamentos = pagamentos;
        estrategias.forEach(e -> this.estrategias.put(e.forma(), e));
        this.caixa = caixa;
        this.relogio = relogio;
    }

    /** Abre o pagamento do pedido; se já existir, devolve o existente (idempotente). */
    public Pagamento abrirPara(PedidoId pedidoId, Dinheiro valorTotal) {
        return pagamentos.buscarPorPedido(pedidoId)
                .orElseGet(() -> pagamentos.salvar(Pagamento.novo(pedidoId, valorTotal)));
    }

    public Pagamento buscarPorPedido(PedidoId pedidoId) {
        return pagamentos.buscarPorPedido(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado para o pedido " + pedidoId));
    }

    public boolean existeParaPedido(PedidoId pedidoId) {
        return pagamentos.buscarPorPedido(pedidoId).isPresent();
    }

    public ResultadoDoPagamento pagar(SolicitacaoDePagamento s) {
        Pagamento pagamento = buscarPorPedido(s.pedidoId());

        // RN2: mesma chave = mesma resposta, sem cobrar de novo
        Optional<Transacao> jaProcessada = pagamento.buscarTransacaoPorChave(s.chaveDeIdempotencia());
        if (jaProcessada.isPresent()) {
            return new ResultadoDoPagamento(pagamento, jaProcessada.get(), true);
        }
        if (s.valor() == null || !s.valor().ehPositivo()) {
            throw new RegraDeNegocioException("O valor a pagar deve ser maior que zero.");
        }
        if (s.valor().ehMaiorQue(pagamento.valorRestante())) {
            throw new RegraDeNegocioException("O valor (" + s.valor() + ") excede o restante a pagar ("
                    + pagamento.valorRestante() + ").");
        }
        EstrategiaDePagamento estrategia = estrategias.get(s.forma());
        if (estrategia == null) {
            throw new RegraDeNegocioException("Forma de pagamento não suportada: " + s.forma());
        }

        Instant agora = Instant.now(relogio);
        ResultadoDaCobranca cobranca = estrategia.cobrar(s.valor(), s.chaveDeIdempotencia(), s.clienteId());
        Transacao transacao = cobranca.aprovada()
                ? Transacao.aprovada(s.forma(), s.valor(), s.chaveDeIdempotencia(), cobranca.referenciaExterna(),
                        s.clienteId(), agora)
                : Transacao.recusada(s.forma(), s.valor(), s.chaveDeIdempotencia(), s.clienteId(), agora);
        pagamento.registrarTransacao(transacao);
        pagamentos.salvar(pagamento);

        if (transacao.aprovada() && s.forma() == FormaDePagamento.DINHEIRO && s.caixaId() != null) {
            caixa.registrarEntradaEmDinheiro(s.caixaId(), s.pedidoId(), s.valor());
        }
        return new ResultadoDoPagamento(pagamento, transacao, false);
    }

    /** RN4: estorna tudo o que foi aprovado (falta de estoque, cancelamento). Sem pagamento, não faz nada. */
    public Optional<Pagamento> estornarSeExistir(PedidoId pedidoId) {
        Optional<Pagamento> encontrado = pagamentos.buscarPorPedido(pedidoId);
        if (encontrado.isEmpty() || !encontrado.get().temTransacaoAprovada()) {
            return Optional.empty();
        }
        Pagamento pagamento = encontrado.get();
        for (Transacao transacao : pagamento.transacoes()) {
            if (transacao.aprovada()) {
                estrategias.get(transacao.forma()).estornar(transacao);
            }
        }
        pagamento.estornarTudo();
        return Optional.of(pagamentos.salvar(pagamento));
    }
}
