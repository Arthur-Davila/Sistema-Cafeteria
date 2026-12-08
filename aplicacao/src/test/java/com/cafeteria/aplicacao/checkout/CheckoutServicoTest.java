package com.cafeteria.aplicacao.checkout;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.StatusDoPagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstoqueIndisponivelException;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.aplicacao.testes.Cenario;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integração F04 + F06: checkout com split, idempotência, estorno por falta de estoque e reserva de 10 min. */
class CheckoutServicoTest {

    final Cenario c = new Cenario();

    /** 4 cappuccinos (R$ 40) + 2 pães de queijo (R$ 10) = R$ 50. */
    Pedido pedidoDe50Reais(ClienteId cliente) {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, cliente);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 4);
        c.pedidoServico.adicionarItem(pedido.id(), c.paoDeQueijo.id(), 2);
        return pedido;
    }

    ParcelaDePagamento parcela(FormaDePagamento forma, int reais, String chave, ClienteId cliente, Caixa caixa) {
        return new ParcelaDePagamento(forma, Dinheiro.reais(reais), chave, cliente, caixa == null ? null : caixa.id());
    }

    // ---- F06 RN1: split

    @Test
    void splitDe50ReaisEntrePontosCartaoEDinheiroConfirmaOPedido() {
        ClienteId cliente = ClienteId.novo();
        c.carteira.definirSaldo(cliente, Dinheiro.reais(20));
        Caixa caixa = c.caixaServico.abrir(FuncionarioId.novo(), Dinheiro.reais(100));
        Pedido pedido = pedidoDe50Reais(cliente);

        ResultadoDoCheckout resultado = c.checkout.pagar(pedido.id(), List.of(
                parcela(FormaDePagamento.PONTOS_FIDELIDADE, 20, "k1", cliente, null),
                parcela(FormaDePagamento.CARTAO_CREDITO, 20, "k2", cliente, null),
                parcela(FormaDePagamento.DINHEIRO, 10, "k3", cliente, caixa)));

        assertEquals(SituacaoDoCheckout.CONFIRMADO, resultado.situacao());
        assertEquals(StatusPedido.RECEBIDO, c.pedidoServico.buscar(pedido.id()).status());
        assertEquals(StatusDoPagamento.QUITADO, resultado.pagamento().status());
        assertEquals(1, c.gateway.autorizacoes);
        assertEquals(Dinheiro.ZERO, c.carteira.saldoEmReais(cliente));
        assertEquals(Dinheiro.reais(10), c.caixaServico.buscar(caixa.id()).totalEmDinheiro());
        assertEquals(46, c.estoque.quantidade(c.cappuccino.id()));
    }

    @Test
    void pagamentoParcialDeixaOPedidoAguardandoPagamento() {
        Pedido pedido = pedidoDe50Reais(null);

        ResultadoDoCheckout resultado = c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 20, "k1", null, null)));

        assertEquals(SituacaoDoCheckout.PAGAMENTO_PENDENTE, resultado.situacao());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, c.pedidoServico.buscar(pedido.id()).status());
        assertEquals(50, c.estoque.quantidade(c.cappuccino.id()));
    }

    @Test
    void pedidoComDescontoTotalPodeSerConfirmadoSemTransacaoDePagamento() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1);
        c.pedidoServico.aplicarDescontoPromocional(pedido.id(), pedido.subtotal());

        ResultadoDoCheckout resultado = c.checkout.pagar(pedido.id(), List.of());

        assertEquals(SituacaoDoCheckout.CONFIRMADO, resultado.situacao());
        assertEquals(Dinheiro.ZERO, resultado.pedido().total());
        assertNull(resultado.pagamento());
        assertEquals(StatusPedido.RECEBIDO, resultado.pedido().status());
    }

    @Test
    void parcelaMaiorQueOValorRestanteERejeitada() {
        Pedido pedido = pedidoDe50Reais(null);
        assertThrows(RegraDeNegocioException.class, () -> c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 60, "k1", null, null))));
    }

    @Test
    void pagarComPontosSemSaldoSuficienteERecusado() {
        ClienteId cliente = ClienteId.novo();
        c.carteira.definirSaldo(cliente, Dinheiro.reais(5));
        Pedido pedido = pedidoDe50Reais(cliente);

        ResultadoDoCheckout resultado = c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.PONTOS_FIDELIDADE, 20, "k1", cliente, null)));

        assertEquals(SituacaoDoCheckout.TRANSACAO_RECUSADA, resultado.situacao());
        assertEquals(Dinheiro.reais(5), c.carteira.saldoEmReais(cliente));
    }

    // ---- F06 RN2: idempotência

    @Test
    void duploCliqueComAMesmaChaveNaoCobraDuasVezesNoCartao() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 2); // R$ 20
        c.pagamentoServico.abrirPara(pedido.id(), pedido.total());
        var solicitacao = new com.cafeteria.aplicacao.pagamento.SolicitacaoDePagamento(pedido.id(),
                FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(20), "chave-do-clique", null, null);

        var primeira = c.pagamentoServico.pagar(solicitacao);
        var repetida = c.pagamentoServico.pagar(solicitacao);

        assertFalse(primeira.repetida());
        assertTrue(repetida.repetida());
        assertEquals(1, c.gateway.autorizacoes);
        assertEquals(1, repetida.pagamento().transacoes().size());
    }

    @Test
    void cartaoRecusadoPermiteTentarDeNovoComOutraChave() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 2); // R$ 20
        c.gateway.aprovar = false;

        ResultadoDoCheckout recusado = c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 20, "tentativa-1", null, null)));
        assertEquals(SituacaoDoCheckout.TRANSACAO_RECUSADA, recusado.situacao());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, c.pedidoServico.buscar(pedido.id()).status());
        assertEquals(50, c.estoque.quantidade(c.cappuccino.id()));

        c.gateway.aprovar = true;
        ResultadoDoCheckout aprovado = c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 20, "tentativa-2", null, null)));
        assertEquals(SituacaoDoCheckout.CONFIRMADO, aprovado.situacao());
    }

    // ---- F04 RN2: reserva de estoque

    @Test
    void oSegundoClienteNaoConseguePegarOUltimoCroissantReservado() {
        Pedido primeiro = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(primeiro.id(), c.croissant.id(), 1);

        Pedido segundo = c.pedidoServico.iniciar(Canal.TOTEM, null);
        assertThrows(EstoqueIndisponivelException.class,
                () -> c.pedidoServico.adicionarItem(segundo.id(), c.croissant.id(), 1));
        assertTrue(c.pedidoServico.buscar(segundo.id()).itens().isEmpty());
    }

    @Test
    void reservaExpiradaMasComEstoqueAindaDisponivelNaoImpedeOPagamento() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.croissant.id(), 1);
        c.relogio.avancar(Duration.ofMinutes(11));

        ResultadoDoCheckout resultado = c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 10, "k1", null, null)));

        assertEquals(SituacaoDoCheckout.CONFIRMADO, resultado.situacao());
        assertEquals(0, c.estoque.quantidade(c.croissant.id()));
    }

    // ---- F06 RN4: estorno automático por falta de estoque

    @Test
    void itemEsgotadoAposOPagamentoGeraEstornoAutomaticoECancelaOPedido() {
        Pedido a = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(a.id(), c.croissant.id(), 1);
        c.relogio.avancar(Duration.ofMinutes(11)); // a reserva de A expira

        Pedido b = c.pedidoServico.iniciar(Canal.TOTEM, null);
        c.pedidoServico.adicionarItem(b.id(), c.croissant.id(), 1);
        ResultadoDoCheckout pagoPorB = c.checkout.pagar(b.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 10, "b1", null, null)));
        assertEquals(SituacaoDoCheckout.CONFIRMADO, pagoPorB.situacao());

        ResultadoDoCheckout pagoPorA = c.checkout.pagar(a.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 10, "a1", null, null)));

        assertEquals(SituacaoDoCheckout.ESTORNADO_POR_FALTA_DE_ESTOQUE, pagoPorA.situacao());
        assertEquals(StatusPedido.CANCELADO, c.pedidoServico.buscar(a.id()).status());
        assertEquals(StatusDoPagamento.ESTORNADO, pagoPorA.pagamento().status());
        assertEquals(List.of("ref-a1"), c.gateway.estornos);
        assertEquals(List.of("Croissant"), c.notificacao.itensIndisponiveis);
    }

    @Test
    void naoEPossivelPagarDuasVezesOMesmoPedidoJaConfirmado() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1);
        c.checkout.pagar(pedido.id(), List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 10, "k1", null, null)));

        assertThrows(RegraDeNegocioException.class, () -> c.checkout.pagar(pedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, 10, "k2", null, null))));
        assertEquals(1, c.gateway.autorizacoes);
    }
}
