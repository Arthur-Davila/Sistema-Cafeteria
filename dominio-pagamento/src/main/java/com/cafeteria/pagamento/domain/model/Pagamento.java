package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Raiz do agregado Pagamento (F06). Um pedido é pago por uma ou mais transações (split, RN1):
 * o pagamento só fica QUITADO quando a soma das transações aprovadas cobre o valor total.
 */
public class Pagamento {

    private final PagamentoId id;
    private final PedidoId pedidoId;
    private final Dinheiro valorTotal;
    private StatusDoPagamento status;
    private final List<Transacao> transacoes;

    private Pagamento(PagamentoId id, PedidoId pedidoId, Dinheiro valorTotal, StatusDoPagamento status,
                      List<Transacao> transacoes) {
        this.id = Objects.requireNonNull(id);
        this.pedidoId = Objects.requireNonNull(pedidoId, "O pedido é obrigatório.");
        this.valorTotal = Objects.requireNonNull(valorTotal, "O valor total é obrigatório.");
        if (!valorTotal.ehPositivo()) {
            throw new RegraDeNegocioException("O valor a pagar deve ser maior que zero.");
        }
        this.status = Objects.requireNonNull(status);
        this.transacoes = new ArrayList<>(transacoes);
    }

    public static Pagamento novo(PedidoId pedidoId, Dinheiro valorTotal) {
        return new Pagamento(PagamentoId.novo(), pedidoId, valorTotal, StatusDoPagamento.PENDENTE, List.of());
    }

    public static Pagamento reconstituir(PagamentoId id, PedidoId pedidoId, Dinheiro valorTotal,
                                         StatusDoPagamento status, List<Transacao> transacoes) {
        return new Pagamento(id, pedidoId, valorTotal, status, transacoes);
    }

    public Dinheiro valorAprovado() {
        return transacoes.stream().filter(Transacao::aprovada).map(Transacao::valor)
                .reduce(Dinheiro.ZERO, Dinheiro::somar);
    }

    public Dinheiro valorRestante() {
        return valorTotal.subtrair(valorAprovado());
    }

    public boolean quitado() {
        return status == StatusDoPagamento.QUITADO;
    }

    public boolean temTransacaoAprovada() {
        return transacoes.stream().anyMatch(Transacao::aprovada);
    }

    /** Idempotência (RN2): se a chave já foi usada, devolve a transação original. */
    public Optional<Transacao> buscarTransacaoPorChave(String chave) {
        return transacoes.stream().filter(t -> t.chaveDeIdempotencia().equals(chave)).findFirst();
    }

    /**
     * Registra o resultado de uma tentativa. Repetir uma chave já registrada devolve a transação original
     * sem duplicar. Uma transação aprovada não pode passar do valor restante.
     */
    public Transacao registrarTransacao(Transacao nova) {
        Optional<Transacao> existente = buscarTransacaoPorChave(nova.chaveDeIdempotencia());
        if (existente.isPresent()) {
            return existente.get();
        }
        if (status != StatusDoPagamento.PENDENTE) {
            throw new RegraDeNegocioException("O pagamento está " + status + " e não aceita novas transações.");
        }
        if (nova.aprovada() && nova.valor().ehMaiorQue(valorRestante())) {
            throw new RegraDeNegocioException("O valor da transação (" + nova.valor()
                    + ") excede o valor restante (" + valorRestante() + ").");
        }
        transacoes.add(nova);
        if (nova.aprovada() && valorRestante().ehZero()) {
            status = StatusDoPagamento.QUITADO;
        }
        return nova;
    }

    /** Estorna todas as transações aprovadas (RN4 do F06). Sem transações aprovadas, não faz nada. */
    public boolean estornarTudo() {
        if (!temTransacaoAprovada()) {
            return false;
        }
        transacoes.stream().filter(Transacao::aprovada).forEach(Transacao::estornar);
        status = StatusDoPagamento.ESTORNADO;
        return true;
    }

    public PagamentoId id() { return id; }
    public PedidoId pedidoId() { return pedidoId; }
    public Dinheiro valorTotal() { return valorTotal; }
    public StatusDoPagamento status() { return status; }
    public List<Transacao> transacoes() { return Collections.unmodifiableList(transacoes); }
}
