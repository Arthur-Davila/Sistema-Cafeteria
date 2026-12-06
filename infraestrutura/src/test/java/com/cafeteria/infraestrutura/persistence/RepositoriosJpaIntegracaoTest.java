package com.cafeteria.infraestrutura.persistence;

import com.cafeteria.infraestrutura.ConfiguracaoDeTesteJpa;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;
import com.cafeteria.pagamento.domain.model.Transacao;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.repository.PedidoRepository;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.repository.ReservaRepository;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.pedido.domain.model.TipoEstacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de integração com banco H2 em memória: confirma que as entidades JPA, os repositórios Spring Data e
 * os adaptadores funcionam de verdade (o MapeamentosTest só confere a conversão em Java).
 */
@SpringBootTest(classes = ConfiguracaoDeTesteJpa.class)
class RepositoriosJpaIntegracaoTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    @Autowired PedidoRepository pedidos;
    @Autowired EstacaoRepository estacoes;
    @Autowired ReservaRepository reservas;
    @Autowired PagamentoRepository pagamentos;
    @Autowired CaixaRepository caixas;

    @Test
    void salvaERecuperaUmPedidoComItensEHistorico() {
        Pedido pedido = Pedido.novo(Canal.APP, ClienteId.novo(), AGORA);
        pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Cappuccino", Dinheiro.reais(10), 2, 3, TipoEstacao.BAR));
        pedido.confirmarPagamento(AGORA);
        pedidos.salvar(pedido);

        Pedido lido = pedidos.buscarPorId(pedido.id()).orElseThrow();

        assertEquals(StatusPedido.RECEBIDO, lido.status());
        assertEquals(Dinheiro.reais(20), lido.total());
        assertEquals(2, lido.historico().size());
        assertTrue(pedidos.listarPorStatus(StatusPedido.RECEBIDO).stream().anyMatch(p -> p.id().equals(pedido.id())));
    }

    @Test
    void atualizaUmPedidoJaSalvo() {
        Pedido pedido = Pedido.novo(Canal.TOTEM, null, AGORA);
        pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Croissant", Dinheiro.reais(10), 1, 2, TipoEstacao.COZINHA));
        pedidos.salvar(pedido);

        pedido.confirmarPagamento(AGORA);
        pedido.definirRoteamento(false, 2);
        pedidos.salvar(pedido);

        Pedido lido = pedidos.buscarPorId(pedido.id()).orElseThrow();
        assertEquals(StatusPedido.RECEBIDO, lido.status());
        assertEquals(2, lido.minutosEstimados());
        assertEquals(1, lido.itens().size());
    }

    @Test
    void salvaEstacaoComFilaEReservaAtiva() {
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", TipoEstacao.BAR);
        bar.enfileirar(PedidoId.novo(), 5, AGORA);
        estacoes.salvar(bar);
        assertEquals(5, estacoes.buscarPorId(bar.id()).orElseThrow().minutosDeEspera());

        ProdutoId produto = ProdutoId.novo();
        PedidoId pedido = PedidoId.novo();
        ReservaDeEstoque reserva = new PoliticaDeReserva().reservar(pedido, produto, 1, 3, List.of(), AGORA);
        reservas.salvar(reserva);
        assertEquals(1, reservas.listarAtivasPorProduto(produto, AGORA).size());
        assertEquals(0, reservas.listarAtivasPorProduto(produto, AGORA.plusSeconds(601)).size());
        assertEquals(1, reservas.listarPorPedido(pedido).size());
    }

    @Test
    void salvaPagamentoComTransacoesEBuscaPorPedido() {
        PedidoId pedido = PedidoId.novo();
        Pagamento pagamento = Pagamento.novo(pedido, Dinheiro.reais(30));
        pagamento.registrarTransacao(Transacao.aprovada(FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(30), "k1", "ref", null, AGORA));
        pagamentos.salvar(pagamento);

        Pagamento lido = pagamentos.buscarPorPedido(pedido).orElseThrow();
        assertTrue(lido.quitado());
        assertEquals(1, lido.transacoes().size());
    }

    @Test
    void salvaCaixaFechadoComQuebra() {
        FuncionarioId operador = FuncionarioId.novo();
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(20), AGORA);
        caixas.salvar(caixa);
        assertTrue(caixas.buscarAbertoDoOperador(operador).isPresent());

        caixa.fechar(Dinheiro.reais(115), AGORA);
        caixas.salvar(caixa);

        Caixa lido = caixas.buscarPorId(caixa.id()).orElseThrow();
        assertTrue(lido.pendenteDeJustificativa());
        assertTrue(caixas.buscarAbertoDoOperador(operador).isEmpty());
    }
}
