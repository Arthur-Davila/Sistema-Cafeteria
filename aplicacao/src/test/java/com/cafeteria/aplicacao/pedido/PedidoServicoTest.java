package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.StatusDoPagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.aplicacao.testes.Cenario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F04: roteamento (RN1), cancelamento (RN3) e notificações por status (Observer). */
class PedidoServicoTest {

    final Cenario c = new Cenario();
    int chave = 0;

    Pedido pedidoPagoDeUmCappuccino() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1);
        c.checkout.pagar(pedido.id(), List.of(new ParcelaDePagamento(FormaDePagamento.CARTAO_CREDITO,
                Dinheiro.reais(10), "chave-" + (++chave), null, null)));
        return c.pedidoServico.buscar(pedido.id());
    }

    @Test
    void pedidoPagoEnfileiradoNaEstacaoCertaComPrazoEstimado() {
        Pedido pedido = pedidoPagoDeUmCappuccino();

        assertEquals(StatusPedido.RECEBIDO, pedido.status());
        assertFalse(pedido.emFilaDeEspera());
        assertEquals(3, pedido.minutosEstimados());
        assertEquals(3, c.estacaoServico.listar().stream()
                .filter(e -> e.id().equals(c.bar.id())).findFirst().orElseThrow().minutosDeEspera());
    }

    @Test
    void estacaoLotadaMandaOPedidoParaAFilaDeEsperaEAvisaOCliente() {
        EstacaoDeProducao bar = c.estacoes.buscarPorId(c.bar.id()).orElseThrow();
        PedidoId antigo = PedidoId.novo();
        bar.enfileirar(antigo, 16, c.relogio.instant());
        c.estacoes.salvar(bar);

        Pedido pedido = pedidoPagoDeUmCappuccino();

        assertTrue(pedido.emFilaDeEspera());
        assertEquals(19, pedido.minutosEstimados());
        assertEquals(List.of(19), c.notificacao.novosPrazos);
        assertEquals(16, c.estacoes.buscarPorId(c.bar.id()).orElseThrow().minutosDeEspera());
    }

    @Test
    void quandoAFilaLivraOPedidoEmEsperaEPromovido() {
        EstacaoDeProducao bar = c.estacoes.buscarPorId(c.bar.id()).orElseThrow();
        PedidoId antigo = PedidoId.novo();
        bar.enfileirar(antigo, 16, c.relogio.instant());
        c.estacoes.salvar(bar);
        Pedido pedido = pedidoPagoDeUmCappuccino();
        assertTrue(pedido.emFilaDeEspera());

        bar.remover(antigo);
        c.estacoes.salvar(bar);
        c.pedidoServico.reprocessarFilaDeEspera();

        Pedido atualizado = c.pedidoServico.buscar(pedido.id());
        assertFalse(atualizado.emFilaDeEspera());
        assertEquals(3, c.estacoes.buscarPorId(c.bar.id()).orElseThrow().minutosDeEspera());
        c.pedidoServico.iniciarPreparo(pedido.id());
    }

    @Test
    void pedidoEmFilaDeEsperaNaoPodeIniciarPreparo() {
        EstacaoDeProducao bar = c.estacoes.buscarPorId(c.bar.id()).orElseThrow();
        bar.enfileirar(PedidoId.novo(), 16, c.relogio.instant());
        c.estacoes.salvar(bar);
        Pedido pedido = pedidoPagoDeUmCappuccino();

        assertThrows(RegraDeNegocioException.class, () -> c.pedidoServico.iniciarPreparo(pedido.id()));
    }

    @Test
    void cicloCompletoNotificaOClienteACadaMudancaDeStatusELiberaAFila() {
        Pedido pedido = pedidoPagoDeUmCappuccino();
        c.pedidoServico.iniciarPreparo(pedido.id());
        c.pedidoServico.marcarComoPronto(pedido.id());
        c.pedidoServico.entregar(pedido.id());

        assertEquals(List.of("AGUARDANDO_PAGAMENTO->RECEBIDO", "RECEBIDO->EM_PREPARO", "EM_PREPARO->PRONTO",
                "PRONTO->ENTREGUE"), c.notificacao.mudancasDeStatus);
        assertEquals(0, c.estacoes.buscarPorId(c.bar.id()).orElseThrow().minutosDeEspera());
    }

    // ---- RN3: cancelamento

    @Test
    void cancelarPedidoRecebidoEstornaODinheiroEDevolveOsItensAoEstoque() {
        Pedido pedido = pedidoPagoDeUmCappuccino();
        assertEquals(49, c.estoque.quantidade(c.cappuccino.id()));

        Pedido cancelado = c.cancelamento.solicitar(pedido.id());

        assertEquals(StatusPedido.CANCELADO, cancelado.status());
        assertEquals(50, c.estoque.quantidade(c.cappuccino.id()));
        assertEquals(StatusDoPagamento.ESTORNADO, c.pagamentoServico.buscarPorPedido(pedido.id()).status());
        assertEquals(1, c.gateway.estornos.size());
        assertEquals(0, c.estacoes.buscarPorId(c.bar.id()).orElseThrow().minutosDeEspera());
    }

    @Test
    void cancelarPedidoEmPreparoExigeAprovacaoDoGerente() {
        Pedido pedido = pedidoPagoDeUmCappuccino();
        c.pedidoServico.iniciarPreparo(pedido.id());

        Pedido pendente = c.cancelamento.solicitar(pedido.id());
        assertEquals(StatusPedido.EM_PREPARO, pendente.status());
        assertTrue(pendente.cancelamentoPendenteDeAprovacao());
        assertEquals(0, c.gateway.estornos.size());

        Pedido cancelado = c.cancelamento.aprovar(pedido.id(), FuncionarioId.novo());
        assertEquals(StatusPedido.CANCELADO, cancelado.status());
        assertEquals(1, c.gateway.estornos.size());
        assertEquals(50, c.estoque.quantidade(c.cappuccino.id()));
    }

    @Test
    void gerenteNegaOCancelamentoENadaEEstornado() {
        Pedido pedido = pedidoPagoDeUmCappuccino();
        c.pedidoServico.iniciarPreparo(pedido.id());
        c.cancelamento.solicitar(pedido.id());

        Pedido mantido = c.cancelamento.negar(pedido.id());

        assertEquals(StatusPedido.EM_PREPARO, mantido.status());
        assertEquals(0, c.gateway.estornos.size());
    }

    @Test
    void cancelarCarrinhoAindaNaoPagoLiberaAReservaDeEstoque() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.croissant.id(), 1);

        c.cancelamento.solicitar(pedido.id());

        Pedido outro = c.pedidoServico.iniciar(Canal.TOTEM, null);
        c.pedidoServico.adicionarItem(outro.id(), c.croissant.id(), 1); // não lança: a reserva foi liberada
        assertEquals(1, c.pedidoServico.buscar(outro.id()).itens().size());
    }

    @Test
    void naoEPossivelAdicionarProdutoForaDoCardapio() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        assertThrows(RegraDeNegocioException.class, () -> c.pedidoServico.adicionarItem(pedido.id(),
                com.cafeteria.compartilhado.domain.ProdutoId.novo(), 1));
    }

    @Test
    void removerItemLiberaAReserva() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.croissant.id(), 1);
        c.pedidoServico.removerItem(pedido.id(), c.croissant.id());

        Pedido outro = c.pedidoServico.iniciar(Canal.TOTEM, null);
        c.pedidoServico.adicionarItem(outro.id(), c.croissant.id(), 1);
        assertEquals(1, c.pedidoServico.buscar(outro.id()).itens().size());
    }

    // ---- F04.4: setor de produção cadastrado ------------------------------------------------------------------

    @Test
    void produtoSemSetorDeProducaoNaoPodeSerAdicionadoAoPedido() {
        var torta = c.novoProdutoSemSetor("Torta", 12, 5);
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);

        RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class,
                () -> c.pedidoServico.adicionarItem(pedido.id(), torta.id(), 1));
        assertTrue(erro.getMessage().contains("setor"));
    }

    @Test
    void setorInativoOuSemEstacaoAtivaImpedeOPedidoDoProduto() {
        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);

        c.estacaoServico.desativar(c.bar.id());
        assertThrows(RegraDeNegocioException.class,
                () -> c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1));
        c.estacaoServico.ativar(c.bar.id());

        c.setorServico.desativar(c.setorBar.id());
        assertThrows(RegraDeNegocioException.class,
                () -> c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1));
    }

    @Test
    void pedidoVaiParaAEstacaoDoSetorCadastradoParaOProduto() {
        var confeitaria = c.setorServico.cadastrar("Confeitaria");
        var forno = c.estacaoServico.cadastrar("Forno de bolos", confeitaria.id());
        c.setorServico.vincularProduto(c.croissant.id(), confeitaria.id());

        Pedido pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.croissant.id(), 1);
        c.checkout.pagar(pedido.id(), List.of(new ParcelaDePagamento(FormaDePagamento.CARTAO_CREDITO,
                Dinheiro.reais(10), "chave-" + (++chave), null, null)));

        assertEquals(2, c.estacaoServico.buscar(forno.id()).minutosDeEspera());
        assertEquals(0, c.estacaoServico.buscar(c.cozinha.id()).minutosDeEspera());
    }

    @Test
    void setorComDuasEstacoesUsaAMenosOcupada() {
        var segundoBar = c.estacaoServico.cadastrar("Bar 2", c.setorBar.id());
        EstacaoDeProducao bar = c.estacoes.buscarPorId(c.bar.id()).orElseThrow();
        bar.enfileirar(PedidoId.novo(), 8, c.relogio.instant());
        c.estacoes.salvar(bar);

        pedidoPagoDeUmCappuccino();

        assertEquals(3, c.estacaoServico.buscar(segundoBar.id()).minutosDeEspera());
        assertEquals(8, c.estacaoServico.buscar(c.bar.id()).minutosDeEspera());
    }

    // ---- F04.7: acompanhamento pelo código ----------------------------------------------------------------------

    @Test
    void clienteEncontraOPedidoPeloCodigoEVeOStatusAtual() {
        Pedido pedido = pedidoPagoDeUmCappuccino();

        assertEquals(StatusPedido.RECEBIDO, c.pedidoServico.buscarPorCodigo(pedido.codigo()).status());
        assertEquals(pedido.id(), c.pedidoServico.buscarPorCodigo(" " + pedido.codigo().toUpperCase() + " ").id());

        c.pedidoServico.iniciarPreparo(pedido.id());
        assertEquals(StatusPedido.EM_PREPARO, c.pedidoServico.buscarPorCodigo(pedido.codigo()).status());
    }

    @Test
    void codigoCurtoOuDesconhecidoEhRecusado() {
        Pedido pedido = pedidoPagoDeUmCappuccino();

        assertThrows(RegraDeNegocioException.class, () -> c.pedidoServico.buscarPorCodigo(null));
        assertThrows(RegraDeNegocioException.class, () -> c.pedidoServico.buscarPorCodigo("abc"));
        assertThrows(RegraDeNegocioException.class, () -> c.pedidoServico.buscarPorCodigo("zzzzzzzz"));
        assertEquals(8, pedido.codigo().length());
    }
}
