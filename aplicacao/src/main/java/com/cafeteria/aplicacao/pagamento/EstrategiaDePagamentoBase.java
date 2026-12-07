package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

/**
 * Padrão TEMPLATE METHOD: fixa o esqueleto da cobrança e do estorno (validações comuns) e deixa para cada forma de
 * pagamento só o passo que muda ({@link #autorizar} e {@link #desfazer}). Combina com o STRATEGY de
 * {@link EstrategiaDePagamento}: o Strategy escolhe a forma, o Template Method garante o mesmo roteiro para todas.
 */
public abstract class EstrategiaDePagamentoBase implements EstrategiaDePagamento {

    private final FormaDePagamento forma;

    protected EstrategiaDePagamentoBase(FormaDePagamento forma) {
        this.forma = forma;
    }

    @Override
    public final FormaDePagamento forma() {
        return forma;
    }

    /** Método-template da cobrança: valida, delega a autorização à subclasse e devolve o resultado. */
    @Override
    public final ResultadoDaCobranca cobrar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId) {
        if (valor == null || !valor.ehPositivo()) {
            return ResultadoDaCobranca.recusada("O valor da cobrança deve ser maior que zero.");
        }
        return autorizar(valor, chaveDeIdempotencia, clienteId);
    }

    /** Método-template do estorno: só estorna transação da própria forma. */
    @Override
    public final void estornar(Transacao transacao) {
        if (transacao == null || transacao.forma() != forma) {
            throw new IllegalArgumentException("Esta estratégia só estorna transações em " + forma + ".");
        }
        desfazer(transacao);
    }

    /** Passo variável: pede a autorização à adquirente, à carteira de pontos etc. */
    protected abstract ResultadoDaCobranca autorizar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId);

    /** Passo variável: devolve o valor pelo meio correspondente. */
    protected abstract void desfazer(Transacao transacao);
}
