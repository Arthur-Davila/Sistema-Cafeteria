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
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import com.cafeteria.pagamento.domain.repository.DescontoEmFolhaRepository;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.repository.ProdutoSetorRepository;
import com.cafeteria.pedido.domain.repository.SetorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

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

    @Autowired SetorRepository setores;
    @Autowired ProdutoSetorRepository produtosPorSetor;
    @Autowired DescontoEmFolhaRepository descontos;
    @Autowired PedidoRepository pedidos;
    @Autowired EstacaoRepository estacoes;
    @Autowired ReservaRepository reservas;
    @Autowired PagamentoRepository pagamentos;
    @Autowired CaixaRepository caixas;
    @Autowired JdbcTemplate jdbc;

    @Test
    void salvaERecuperaUmPedidoComItensEHistorico() {
        Pedido pedido = Pedido.novo(Canal.APP, ClienteId.novo(), AGORA);
        pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Cappuccino", Dinheiro.reais(10), 2, 3, SetorId.novo()));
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
        pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Croissant", Dinheiro.reais(10), 1, 2, SetorId.novo()));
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
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", SetorId.novo());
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

    @Test
    void salvaSetorBuscaPorNomeSemDiferenciarMaiusculasEVinculaProduto() {
        SetorDeProducao confeitaria = setores.salvar(SetorDeProducao.novo("Confeitaria Teste"));

        assertEquals(confeitaria.id(), setores.buscarPorNome("confeitaria teste").orElseThrow().id());
        assertTrue(setores.listarTodos().stream().anyMatch(s -> s.id().equals(confeitaria.id())));

        ProdutoId produto = ProdutoId.novo();
        produtosPorSetor.vincular(produto, confeitaria.id());
        assertEquals(confeitaria.id(), produtosPorSetor.setorDo(produto).orElseThrow());

        SetorDeProducao outro = setores.salvar(SetorDeProducao.novo("Outro Setor Teste"));
        produtosPorSetor.vincular(produto, outro.id());
        assertEquals(outro.id(), produtosPorSetor.setorDo(produto).orElseThrow());
        assertEquals(outro.id(), produtosPorSetor.todos().get(produto));
    }

    @Test
    void salvaDescontoEmFolhaEEncontraOVigenteDoCaixa() {
        FuncionarioId operador = FuncionarioId.novo();
        FuncionarioId gerente = FuncionarioId.novo();
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.fechar(Dinheiro.reais(90), AGORA);
        caixa.justificarQuebra(gerente, "Troco entregue a mais ao cliente");
        caixas.salvar(caixa);

        DescontoEmFolha desconto = descontos.salvar(DescontoEmFolha.registrar(caixa, Dinheiro.reais(10), gerente,
                "Falta de caixa por erro de troco", AGORA));

        assertEquals(desconto.id(), descontos.buscarVigenteDoCaixa(caixa.id()).orElseThrow().id());
        assertEquals(1, descontos.listarDoOperador(operador).size());

        desconto.cancelar(gerente, "Decisão revista pelo gerente", AGORA);
        descontos.salvar(desconto);
        assertEquals(StatusDoDesconto.CANCELADO, descontos.buscarPorId(desconto.id()).orElseThrow().status());
        assertTrue(descontos.buscarVigenteDoCaixa(caixa.id()).isEmpty());
    }

    @Test
    void listarEmFilaDeEsperaIgnoraPedidoLegadoRecebidoSemSetorForaDaFila() {
        Pedido naFila = Pedido.novo(Canal.APP, ClienteId.novo(), AGORA);
        naFila.adicionarItem(new ItemPedido(
                ProdutoId.novo(), "Cappuccino", Dinheiro.reais(10), 1, 3, SetorId.novo()));
        naFila.confirmarPagamento(AGORA);
        naFila.definirRoteamento(true, 19);
        pedidos.salvar(naFila);

        Pedido legado = Pedido.novo(Canal.APP, ClienteId.novo(), AGORA);
        legado.adicionarItem(new ItemPedido(
                ProdutoId.novo(), "Espresso", Dinheiro.reais(8), 1, 2, SetorId.novo()));
        legado.confirmarPagamento(AGORA);
        legado.definirRoteamento(false, 8);
        pedidos.salvar(legado);

        jdbc.update(
                "UPDATE pedido_item SET setor_id = NULL WHERE pedido_id = ?",
                legado.id().valor());

        List<Pedido> resultado = pedidos.listarEmFilaDeEspera();

        assertEquals(1, resultado.size());
        assertEquals(naFila.id(), resultado.get(0).id());
        assertTrue(resultado.get(0).emFilaDeEspera());
    }
}