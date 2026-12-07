package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    static ItemPedido item(ProdutoId id, String nome, int preco, int quantidade, TipoEstacao estacao) {
        return new ItemPedido(id, nome, Dinheiro.reais(preco), quantidade, 3, estacao);
    }

    static Pedido pedidoComUmCafe() {
        Pedido pedido = Pedido.novo(Canal.APP, null, AGORA);
        pedido.adicionarItem(item(ProdutoId.novo(), "Cappuccino", 12, 1, TipoEstacao.BAR));
        return pedido;
    }

    static Pedido pedidoRecebido() {
        Pedido pedido = pedidoComUmCafe();
        pedido.confirmarPagamento(AGORA);
        return pedido;
    }

    @Test
    void pedidoNovoComecaAguardandoPagamento() {
        Pedido pedido = Pedido.novo(Canal.TOTEM, null, AGORA);
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, pedido.status());
        assertEquals(1, pedido.historico().size());
    }

    @Test
    void adicionarOMesmoProdutoSomaAQuantidade() {
        ProdutoId cafe = ProdutoId.novo();
        Pedido pedido = Pedido.novo(Canal.APP, null, AGORA);
        pedido.adicionarItem(item(cafe, "Espresso", 8, 1, TipoEstacao.BAR));
        pedido.adicionarItem(item(cafe, "Espresso", 8, 2, TipoEstacao.BAR));
        assertEquals(1, pedido.itens().size());
        assertEquals(3, pedido.itens().get(0).quantidade());
        assertEquals(Dinheiro.reais(24), pedido.total());
    }

    @Test
    void totalSomaOsSubtotaisDosItens() {
        Pedido pedido = Pedido.novo(Canal.APP, null, AGORA);
        pedido.adicionarItem(item(ProdutoId.novo(), "Cappuccino", 12, 2, TipoEstacao.BAR));
        pedido.adicionarItem(item(ProdutoId.novo(), "Pão de queijo", 6, 3, TipoEstacao.COZINHA));
        assertEquals(Dinheiro.reais(42), pedido.total());
    }

    @Test
    void pedidoSemItensNaoPodeSerConfirmado() {
        Pedido pedido = Pedido.novo(Canal.APP, null, AGORA);
        assertThrows(RegraDeNegocioException.class, () -> pedido.confirmarPagamento(AGORA));
    }

    @Test
    void naoEPossivelAlterarItensDepoisDoPagamento() {
        Pedido pedido = pedidoRecebido();
        assertThrows(RegraDeNegocioException.class,
                () -> pedido.adicionarItem(item(ProdutoId.novo(), "Bolo", 9, 1, TipoEstacao.COZINHA)));
    }

    @Test
    void confirmarPagamentoMarcaOPedidoComoRecebido() {
        Pedido pedido = pedidoRecebido();
        assertEquals(StatusPedido.RECEBIDO, pedido.status());
        assertTrue(pedido.foiPago());
    }

    // RN3: cancelamento

    @Test
    void clienteCancelaPedidoAindaNaoPagoNaHora() {
        Pedido pedido = pedidoComUmCafe();
        pedido.solicitarCancelamento(AGORA);
        assertEquals(StatusPedido.CANCELADO, pedido.status());
        assertFalse(pedido.foiPago());
    }

    @Test
    void clienteCancelaPedidoRecebidoSemPrecisarDeAprovacao() {
        Pedido pedido = pedidoRecebido();
        pedido.solicitarCancelamento(AGORA);
        assertEquals(StatusPedido.CANCELADO, pedido.status());
        assertTrue(pedido.foiPago());
    }

    @Test
    void cancelamentoEmPreparoFicaPendenteAteOGerenteAprovar() {
        Pedido pedido = pedidoRecebido();
        pedido.iniciarPreparo(AGORA);
        pedido.solicitarCancelamento(AGORA);
        assertEquals(StatusPedido.EM_PREPARO, pedido.status());
        assertTrue(pedido.cancelamentoPendenteDeAprovacao());

        pedido.aprovarCancelamento(FuncionarioId.novo(), AGORA);
        assertEquals(StatusPedido.CANCELADO, pedido.status());
        assertFalse(pedido.cancelamentoPendenteDeAprovacao());
    }

    @Test
    void gerenteNegaOCancelamentoEOPreparoContinua() {
        Pedido pedido = pedidoRecebido();
        pedido.iniciarPreparo(AGORA);
        pedido.solicitarCancelamento(AGORA);
        pedido.negarCancelamento();
        assertEquals(StatusPedido.EM_PREPARO, pedido.status());
        assertFalse(pedido.cancelamentoPendenteDeAprovacao());
    }

    @Test
    void naoEPossivelAprovarCancelamentoQueNaoFoiSolicitado() {
        Pedido pedido = pedidoRecebido();
        pedido.iniciarPreparo(AGORA);
        assertThrows(RegraDeNegocioException.class, () -> pedido.aprovarCancelamento(FuncionarioId.novo(), AGORA));
    }

    @Test
    void pedidoProntoNaoPodeMaisSerCancelado() {
        Pedido pedido = pedidoRecebido();
        pedido.iniciarPreparo(AGORA);
        pedido.marcarComoPronto(AGORA);
        assertThrows(RegraDeNegocioException.class, () -> pedido.solicitarCancelamento(AGORA));
    }

    // ciclo de vida

    @Test
    void pedidoEmFilaDeEsperaNaoPodeIniciarPreparo() {
        Pedido pedido = pedidoRecebido();
        pedido.definirRoteamento(true, 25);
        assertThrows(RegraDeNegocioException.class, () -> pedido.iniciarPreparo(AGORA));
    }

    @Test
    void cicloDeVidaCompletoRegistraTodoOHistorico() {
        Pedido pedido = pedidoRecebido();
        pedido.definirRoteamento(false, 3);
        pedido.iniciarPreparo(AGORA);
        pedido.marcarComoPronto(AGORA);
        pedido.entregar(AGORA);
        assertEquals(StatusPedido.ENTREGUE, pedido.status());
        assertEquals(5, pedido.historico().size());
    }

    @Test
    void naoEPossivelPularEtapasDoCiclo() {
        Pedido pedido = pedidoRecebido();
        assertThrows(RegraDeNegocioException.class, () -> pedido.marcarComoPronto(AGORA));
        assertThrows(RegraDeNegocioException.class, () -> pedido.entregar(AGORA));
    }

    @Test
    void itemRejeitaQuantidadeEPrecoInvalidos() {
        ProdutoId id = ProdutoId.novo();
        assertThrows(RegraDeNegocioException.class,
                () -> new ItemPedido(id, "X", Dinheiro.reais(5), 0, 3, TipoEstacao.BAR));
        assertThrows(RegraDeNegocioException.class,
                () -> new ItemPedido(id, "X", Dinheiro.ZERO, 1, 3, TipoEstacao.BAR));
    }
}
