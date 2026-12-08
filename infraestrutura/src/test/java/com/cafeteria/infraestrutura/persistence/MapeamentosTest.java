package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.model.StatusDoCaixa;
import com.cafeteria.pagamento.domain.model.Transacao;
import com.cafeteria.infraestrutura.persistence.pagamento.CaixaJpa;
import com.cafeteria.infraestrutura.persistence.pagamento.DescontoEmFolhaJpa;
import com.cafeteria.infraestrutura.persistence.pagamento.PagamentoJpa;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.infraestrutura.persistence.pedido.EstacaoJpa;
import com.cafeteria.infraestrutura.persistence.pedido.SetorJpa;
import com.cafeteria.infraestrutura.persistence.pedido.PedidoJpa;
import com.cafeteria.infraestrutura.persistence.pedido.ReservaJpa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Garante que a conversão domínio -> JPA -> domínio não perde nada. Não precisa de banco de dados:
 * o mapeamento é código Java comum (as anotações JPA são só metadados para o Hibernate).
 */
class MapeamentosTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    @Test
    void pedidoSobreviveAIdaEVolta() {
        Pedido original = Pedido.novo(Canal.APP, ClienteId.novo(), AGORA);
        original.adicionarItem(new ItemPedido(
                ProdutoId.novo(), "Cappuccino", Dinheiro.de("12.50"), 2, 3, SetorId.novo()));
        original.adicionarItem(new ItemPedido(
                ProdutoId.novo(), "P\u00e3o de queijo", Dinheiro.reais(6), 1, 4, SetorId.novo()));
        original.aplicarDescontoPromocional(Dinheiro.reais(5));
        original.confirmarPagamento(AGORA);
        original.definirRoteamento(false, 7);
        original.iniciarPreparo(AGORA);
        original.solicitarCancelamento(AGORA); // fica pendente de aprovação do gerente

        Pedido volta = PedidoJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals(StatusPedido.EM_PREPARO, volta.status());
        assertEquals(original.canal(), volta.canal());
        assertEquals(original.clienteId(), volta.clienteId());
        assertEquals(original.itens(), volta.itens());
        assertEquals(Dinheiro.de("31.00"), volta.subtotal());
        assertEquals(Dinheiro.reais(5), volta.descontoPromocional());
        assertEquals(Dinheiro.de("26.00"), volta.total());
        assertEquals(original.historico(), volta.historico());
        assertEquals(7, volta.minutosEstimados());
        assertTrue(volta.cancelamentoPendenteDeAprovacao());
        assertTrue(volta.foiPago());
    }

    @Test
    void pedidoAnonimoMantemClienteNulo() {
        Pedido original = Pedido.novo(Canal.TOTEM, null, AGORA);
        Pedido volta = PedidoJpa.de(original).paraDominio();
        assertEquals(null, volta.clienteId());
    }

    @Test
    void estacaoSobreviveAIdaEVoltaComAFila() {
        EstacaoDeProducao original = EstacaoDeProducao.nova("Bar", SetorId.novo());
        original.enfileirar(PedidoId.novo(), 4, AGORA);
        original.enfileirar(PedidoId.novo(), 9, AGORA);
        original.desativar();

        EstacaoDeProducao volta = EstacaoJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals("Bar", volta.nome());
        assertEquals(false, volta.ativa());
        assertEquals(13, volta.minutosDeEspera());
        assertEquals(original.fila(), volta.fila());
    }

    @Test
    void reservaSobreviveAIdaEVolta() {
        ReservaDeEstoque original = new PoliticaDeReserva().reservar(PedidoId.novo(), ProdutoId.novo(), 2, 5, List.of(), AGORA);
        original.consumir(AGORA);

        ReservaDeEstoque volta = ReservaJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals(original.status(), volta.status());
        assertEquals(original.quantidade(), volta.quantidade());
        assertEquals(original.expiraEm(), volta.expiraEm());
    }

    @Test
    void pagamentoSobreviveAIdaEVoltaComTransacoes() {
        Pagamento original = Pagamento.novo(PedidoId.novo(), Dinheiro.reais(50));
        original.registrarTransacao(Transacao.recusada(FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(30), "k0", null, AGORA));
        original.registrarTransacao(Transacao.aprovada(FormaDePagamento.PONTOS_FIDELIDADE, Dinheiro.reais(20), "k1", null, ClienteId.novo(), AGORA));
        original.registrarTransacao(Transacao.aprovada(FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(30), "k2", "ref-9", null, AGORA));

        Pagamento volta = PagamentoJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals(original.status(), volta.status());
        assertEquals(Dinheiro.reais(50), volta.valorAprovado());
        assertEquals(3, volta.transacoes().size());
        assertEquals("ref-9", volta.transacoes().get(2).referenciaExterna());
        assertTrue(volta.buscarTransacaoPorChave("k1").isPresent());
        assertTrue(volta.quitado());
    }

    @Test
    void caixaFechadoComQuebraJustificadaSobreviveAIdaEVolta() {
        Caixa original = Caixa.abrir(FuncionarioId.novo(), Dinheiro.reais(100), AGORA);
        original.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(30), AGORA);
        original.fechar(Dinheiro.reais(125), AGORA);
        FuncionarioId gerente = FuncionarioId.novo();
        original.justificarQuebra(gerente, "Troco entregue a mais ao cliente");

        Caixa volta = CaixaJpa.de(original).paraDominio();

        assertEquals(StatusDoCaixa.FECHADO, volta.status());
        assertEquals(Dinheiro.reais(130), volta.valorEsperadoEmGaveta());
        assertEquals(new BigDecimal("-5.00"), volta.quebra().orElseThrow().diferenca());
        assertEquals(gerente, volta.quebra().orElseThrow().justificadaPor());
        assertEquals("Troco entregue a mais ao cliente", volta.quebra().orElseThrow().justificativa());
        assertEquals(1, volta.movimentos().size());
    }

    @Test
    void caixaAbertoSemQuebraSobreviveAIdaEVolta() {
        Caixa original = Caixa.abrir(FuncionarioId.novo(), Dinheiro.reais(100), AGORA);

        Caixa volta = CaixaJpa.de(original).paraDominio();

        assertEquals(StatusDoCaixa.ABERTO, volta.status());
        assertTrue(volta.quebra().isEmpty());
        assertEquals(null, volta.valorInformado());
    }

    @Test
    void setorSobreviveAIdaEVolta() {
        com.cafeteria.pedido.domain.model.SetorDeProducao original =
                com.cafeteria.pedido.domain.model.SetorDeProducao.novo("Confeitaria");
        original.desativar();

        com.cafeteria.pedido.domain.model.SetorDeProducao volta = SetorJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals("Confeitaria", volta.nome());
        assertEquals(false, volta.ativo());
    }

    @Test
    void caixaComSangriaESuprimentoSobreviveAIdaEVolta() {
        FuncionarioId operador = FuncionarioId.novo();
        Caixa original = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        original.registrarSangria(Dinheiro.reais(40), "Levar dinheiro ao cofre", operador, AGORA);
        original.registrarSuprimento(Dinheiro.reais(10), "Moedas para troco", operador, AGORA);

        Caixa volta = CaixaJpa.de(original).paraDominio();

        assertEquals(2, volta.ajustes().size());
        assertEquals(Dinheiro.reais(40), volta.totalDeSangrias());
        assertEquals(Dinheiro.reais(10), volta.totalDeSuprimentos());
        assertEquals(Dinheiro.reais(70), volta.valorEsperadoEmGaveta());
        assertEquals("Levar dinheiro ao cofre", volta.ajustes().get(0).motivo());
    }

    @Test
    void descontoEmFolhaSobreviveAIdaEVolta() {
        FuncionarioId operador = FuncionarioId.novo();
        FuncionarioId gerente = FuncionarioId.novo();
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.fechar(Dinheiro.reais(92), AGORA);
        caixa.justificarQuebra(gerente, "Troco entregue a mais ao cliente");
        com.cafeteria.pagamento.domain.model.DescontoEmFolha original =
                com.cafeteria.pagamento.domain.model.DescontoEmFolha.registrar(caixa, Dinheiro.reais(8), gerente,
                        "Falta de caixa por erro de troco", AGORA);
        original.cancelar(gerente, "Diferença encontrada depois", AGORA);

        com.cafeteria.pagamento.domain.model.DescontoEmFolha volta = DescontoEmFolhaJpa.de(original).paraDominio();

        assertEquals(original.id(), volta.id());
        assertEquals(caixa.id(), volta.caixaId());
        assertEquals(operador, volta.operadorId());
        assertEquals(Dinheiro.reais(8), volta.valor());
        assertEquals(com.cafeteria.pagamento.domain.model.StatusDoDesconto.CANCELADO, volta.status());
        assertEquals("Diferença encontrada depois", volta.motivoDoCancelamento());
    }
}
