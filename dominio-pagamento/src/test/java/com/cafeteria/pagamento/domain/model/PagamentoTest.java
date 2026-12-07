package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RN1 (split), RN2 (idempotência) e RN4 (estorno) do F06. */
class PagamentoTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    static Transacao aprovada(FormaDePagamento forma, int reais, String chave) {
        return Transacao.aprovada(forma, Dinheiro.reais(reais), chave, "ref-" + chave, null, AGORA);
    }

    static Pagamento pagamentoDe(int reais) {
        return Pagamento.novo(PedidoId.novo(), Dinheiro.reais(reais));
    }

    @Test
    void splitDe50ReaisEmTresFormasQuitaOPagamento() {
        Pagamento pagamento = pagamentoDe(50);
        pagamento.registrarTransacao(Transacao.aprovada(FormaDePagamento.PONTOS_FIDELIDADE, Dinheiro.reais(20), "a", null, ClienteId.novo(), AGORA));
        assertFalse(pagamento.quitado());
        pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 20, "b"));
        assertEquals(Dinheiro.reais(10), pagamento.valorRestante());
        assertFalse(pagamento.quitado());
        pagamento.registrarTransacao(aprovada(FormaDePagamento.DINHEIRO, 10, "c"));

        assertTrue(pagamento.quitado());
        assertEquals(StatusDoPagamento.QUITADO, pagamento.status());
        assertEquals(Dinheiro.reais(50), pagamento.valorAprovado());
    }

    @Test
    void transacaoNaoPodeExcederOValorRestante() {
        Pagamento pagamento = pagamentoDe(30);
        pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 20, "a"));
        assertThrows(RegraDeNegocioException.class,
                () -> pagamento.registrarTransacao(aprovada(FormaDePagamento.DINHEIRO, 11, "b")));
    }

    @Test
    void repetirAChaveDevolveATransacaoOriginalSemDuplicar() {
        Pagamento pagamento = pagamentoDe(50);
        Transacao primeira = pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 20, "mesma-chave"));
        Transacao repetida = pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 20, "mesma-chave"));

        assertSame(primeira, repetida);
        assertEquals(1, pagamento.transacoes().size());
        assertEquals(Dinheiro.reais(20), pagamento.valorAprovado());
    }

    @Test
    void transacaoRecusadaNaoContaParaOValorPago() {
        Pagamento pagamento = pagamentoDe(20);
        pagamento.registrarTransacao(Transacao.recusada(FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(20), "a", null, AGORA));

        assertEquals(Dinheiro.reais(20), pagamento.valorRestante());
        assertFalse(pagamento.quitado());
        assertFalse(pagamento.temTransacaoAprovada());
    }

    @Test
    void estornarTudoEstornaSomenteAsTransacoesAprovadas() {
        Pagamento pagamento = pagamentoDe(30);
        pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 30, "a"));

        assertTrue(pagamento.estornarTudo());

        assertEquals(StatusDoPagamento.ESTORNADO, pagamento.status());
        assertEquals(StatusDaTransacao.ESTORNADA, pagamento.transacoes().get(0).status());
        assertEquals(Dinheiro.ZERO, pagamento.valorAprovado());
    }

    @Test
    void semTransacaoAprovadaNaoHaNadaParaEstornar() {
        assertFalse(pagamentoDe(30).estornarTudo());
    }

    @Test
    void pagamentoEstornadoNaoAceitaNovasTransacoes() {
        Pagamento pagamento = pagamentoDe(30);
        pagamento.registrarTransacao(aprovada(FormaDePagamento.CARTAO_CREDITO, 30, "a"));
        pagamento.estornarTudo();

        assertThrows(RegraDeNegocioException.class,
                () -> pagamento.registrarTransacao(aprovada(FormaDePagamento.DINHEIRO, 5, "b")));
    }

    @Test
    void transacaoExigeChaveDeIdempotenciaEValorPositivo() {
        assertThrows(RegraDeNegocioException.class,
                () -> Transacao.aprovada(FormaDePagamento.DINHEIRO, Dinheiro.reais(5), " ", null, null, AGORA));
        assertThrows(RegraDeNegocioException.class,
                () -> Transacao.aprovada(FormaDePagamento.DINHEIRO, Dinheiro.ZERO, "k", null, null, AGORA));
    }
}
