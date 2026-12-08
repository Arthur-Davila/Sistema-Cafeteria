package com.cafeteria.aplicacao.bdd;

import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.aplicacao.checkout.ResultadoDoCheckout;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.aplicacao.pagamento.SolicitacaoDePagamento;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.StatusDoPagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstoqueIndisponivelException;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.aplicacao.testes.Cenario;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Passos dos cenários do F04 e do F06. Uma única classe de passos para que o estado do cenário
 * (pedido, caixa, resultado) seja compartilhado sem precisar de injeção de dependência.
 * O Cucumber cria uma instância nova a cada cenário.
 */
public class Passos {

    private Cenario c;
    private Pedido pedido;          // o pedido (ou "primeiro cliente") do cenário
    private Pedido segundoPedido;   // "outro cliente"
    private Pedido acompanhado;    // o pedido como o cliente o vê na tela de acompanhamento
    private Caixa caixa;
    private DescontoEmFolha desconto;
    private ClienteId cliente = ClienteId.novo();
    private RegraDeNegocioException erro;
    private int chaves = 0;

    @Before
    public void preparar() {
        c = new Cenario();
    }

    // ------------------------------------------------------------------ contexto e estoque

    @Dado("que a cafeteria tem as estações {string} e {string}")
    public void estacoes(String bar, String cozinha) {
        // as estações Bar e Cozinha já são criadas pelo Cenario
        assertEquals("Bar", c.bar.nome());
        assertEquals("Cozinha", c.cozinha.nome());
    }

    @Dado("que existe o produto {string} com {int} unidade(s) em estoque")
    public void produtoComEstoque(String nome, int quantidade) {
        c.estoque.definir(c.produtoPorNome(nome).id(), quantidade);
    }

    @Dado("que a estação {string} tem {int} minutos de espera")
    public void estacaoComEspera(String nome, int minutos) {
        EstacaoDeProducao estacao = c.estacoes.listarTodas().stream()
                .filter(e -> e.nome().equals(nome)).findFirst().orElseThrow();
        estacao.enfileirar(PedidoId.novo(), minutos, c.relogio.instant());
        c.estacoes.salvar(estacao);
    }

    @Quando("passam {int} minutos")
    public void passamMinutos(int minutos) {
        c.relogio.avancar(Duration.ofMinutes(minutos));
    }

    // ------------------------------------------------------------------ setores de produção (F04.4)

    @Dado("que o gerente cadastrou o setor {string} com a estação {string}")
    public void setorComEstacao(String setor, String estacao) {
        SetorDeProducao novo = c.setorServico.cadastrar(setor);
        c.estacaoServico.cadastrar(estacao, novo.id());
    }

    @E("o produto {string} foi vinculado ao setor {string}")
    public void produtoVinculadoAoSetor(String produto, String setor) {
        SetorDeProducao encontrado = c.setorServico.listar().stream()
                .filter(s -> s.nome().equals(setor)).findFirst().orElseThrow();
        c.setorServico.vincularProduto(c.produtoPorNome(produto).id(), encontrado.id());
    }

    @Quando("um cliente paga um pedido com {int} {string}")
    public void umClientePagaUmPedido(int quantidade, String produto) {
        pedidoPago(quantidade, produto);
    }

    @Então("o pedido entrou na fila da estação {string}")
    public void pedidoNaFilaDaEstacao(String nome) {
        EstacaoDeProducao estacao = c.estacoes.listarTodas().stream()
                .filter(e -> e.nome().equals(nome)).findFirst().orElseThrow();
        assertTrue(estacao.fila().stream().anyMatch(f -> f.pedidoId().equals(pedido.id())));
    }

    @E("a estação {string} está sem fila")
    public void estacaoSemFila(String nome) {
        EstacaoDeProducao estacao = c.estacoes.listarTodas().stream()
                .filter(e -> e.nome().equals(nome)).findFirst().orElseThrow();
        assertTrue(estacao.fila().isEmpty());
    }

    @Dado("que existe o produto novo {string} sem setor de produção")
    public void produtoNovoSemSetor(String nome) {
        c.novoProdutoSemSetor(nome, 12, 5);
    }

    @Quando("um cliente tenta adicionar {int} {string} ao pedido")
    public void clienteTentaAdicionarAoPedido(int quantidade, String produto) {
        pedido = c.pedidoServico.iniciar(Canal.APP, cliente);
        try {
            c.pedidoServico.adicionarItem(pedido.id(), c.produtoPorNome(produto).id(), quantidade);
        } catch (RegraDeNegocioException e) {
            erro = e;
        }
    }

    @Então("o cliente é informado de que o produto ainda não tem setor de produção")
    public void clienteInformadoSemSetor() {
        assertNotNull(erro);
        assertTrue(erro.getMessage().contains("setor de produção"));
    }

    // ------------------------------------------------------------------ acompanhamento pelo cliente (F04.7)

    @Quando("o cliente consulta o pedido pelo código")
    public void clienteConsultaPeloCodigo() {
        acompanhado = c.pedidoServico.buscarPorCodigo(pedido.codigo());
    }

    @Então("o acompanhamento mostra o status {string}")
    public void acompanhamentoMostra(String status) {
        assertEquals(StatusPedido.valueOf(status), acompanhado.status());
    }

    // ------------------------------------------------------------------ carrinho e reserva

    @Dado("um cliente com o carrinho contendo {int} {string}")
    public void carrinhoDoPrimeiroCliente(int quantidade, String produto) {
        pedido = c.pedidoServico.iniciar(Canal.APP, cliente);
        c.pedidoServico.adicionarItem(pedido.id(), c.produtoPorNome(produto).id(), quantidade);
    }

    @Quando("outro cliente tenta adicionar {int} {string} ao carrinho")
    public void outroClienteTentaAdicionar(int quantidade, String produto) {
        segundoPedido = c.pedidoServico.iniciar(Canal.TOTEM, null);
        try {
            c.pedidoServico.adicionarItem(segundoPedido.id(), c.produtoPorNome(produto).id(), quantidade);
        } catch (RegraDeNegocioException e) {
            erro = e;
        }
    }

    @Quando("outro cliente adiciona {int} {string} ao carrinho")
    public void outroClienteAdiciona(int quantidade, String produto) {
        segundoPedido = c.pedidoServico.iniciar(Canal.TOTEM, null);
        c.pedidoServico.adicionarItem(segundoPedido.id(), c.produtoPorNome(produto).id(), quantidade);
    }

    @Então("o segundo cliente é informado de que o item está indisponível")
    public void segundoClienteInformado() {
        assertNotNull(erro);
        assertTrue(erro instanceof EstoqueIndisponivelException);
    }

    @Então("o carrinho do segundo cliente contém {int} {string}")
    public void carrinhoDoSegundo(int quantidade, String produto) {
        Pedido atual = c.pedidoServico.buscar(segundoPedido.id());
        assertEquals(1, atual.itens().size());
        assertEquals(quantidade, atual.itens().get(0).quantidade());
        assertEquals(produto, atual.itens().get(0).nomeProduto());
    }

    // ------------------------------------------------------------------ pedido pago, roteamento, cancelamento

    @Dado("um pedido pago com {int} {string}")
    public void pedidoPago(int quantidade, String produto) {
        pedido = c.pedidoServico.iniciar(Canal.APP, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.produtoPorNome(produto).id(), quantidade);
        Dinheiro total = c.pedidoServico.buscar(pedido.id()).total();
        c.checkout.pagar(pedido.id(), List.of(parcela(FormaDePagamento.CARTAO_CREDITO, total, null, null)));
    }

    @Então("o pedido está na fila de espera com prazo de {int} minutos")
    public void pedidoNaFilaDeEspera(int minutos) {
        Pedido atual = c.pedidoServico.buscar(pedido.id());
        assertTrue(atual.emFilaDeEspera());
        assertEquals(minutos, atual.minutosEstimados());
    }

    @Então("o pedido não está na fila de espera e tem prazo de {int} minutos")
    public void pedidoSemEspera(int minutos) {
        Pedido atual = c.pedidoServico.buscar(pedido.id());
        assertFalse(atual.emFilaDeEspera());
        assertEquals(minutos, atual.minutosEstimados());
    }

    @E("o cliente foi avisado do novo prazo de {int} minutos")
    public void clienteAvisadoDoPrazo(int minutos) {
        assertTrue(c.notificacao.novosPrazos.contains(minutos));
    }

    @E("o preparo do pedido foi iniciado")
    public void preparoIniciado() {
        c.pedidoServico.iniciarPreparo(pedido.id());
    }

    @Quando("o cliente cancela o pedido")
    public void clienteCancela() {
        c.cancelamento.solicitar(pedido.id());
    }

    @Quando("o gerente aprova o cancelamento")
    public void gerenteAprova() {
        c.cancelamento.aprovar(pedido.id(), FuncionarioId.novo());
    }

    @Então("o pedido está {string}")
    public void pedidoEstaCom(String status) {
        assertEquals(StatusPedido.valueOf(status), c.pedidoServico.buscar(pedido.id()).status());
    }

    @Então("o pedido continua {string} aguardando aprovação")
    public void pedidoContinuaAguardando(String status) {
        Pedido atual = c.pedidoServico.buscar(pedido.id());
        assertEquals(StatusPedido.valueOf(status), atual.status());
        assertTrue(atual.cancelamentoPendenteDeAprovacao());
    }

    @E("o valor pago foi estornado")
    public void valorEstornado() {
        assertEquals(StatusDoPagamento.ESTORNADO, c.pagamentoServico.buscarPorPedido(pedido.id()).status());
        assertFalse(c.gateway.estornos.isEmpty());
    }

    // ------------------------------------------------------------------ pagamento

    @Dado("um cliente com {int} reais de saldo de fidelidade")
    public void saldoDeFidelidade(int reais) {
        c.carteira.definirSaldo(cliente, Dinheiro.reais(reais));
    }

    @Dado("um caixa aberto com {int} reais")
    public void caixaAberto(int reais) {
        caixa = c.caixaServico.abrir(FuncionarioId.novo(), Dinheiro.reais(reais));
    }

    @Dado("um pedido de {int} reais")
    public void pedidoDeReais(int reais) {
        assertEquals(0, reais % 10, "Use valores múltiplos de 10 (o cappuccino custa R$ 10).");
        pedido = c.pedidoServico.iniciar(Canal.APP, cliente);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), reais / 10);
    }

    @Quando("o cliente paga {int} reais com pontos, {int} reais com cartão e {int} reais em dinheiro")
    public void pagamentoComSplit(int pontos, int cartao, int dinheiro) {
        c.checkout.pagar(pedido.id(), List.of(
                parcela(FormaDePagamento.PONTOS_FIDELIDADE, Dinheiro.reais(pontos), cliente, null),
                parcela(FormaDePagamento.CARTAO_CREDITO, Dinheiro.reais(cartao), cliente, null),
                parcela(FormaDePagamento.DINHEIRO, Dinheiro.reais(dinheiro), cliente, caixa)));
    }

    @Então("o pagamento está quitado")
    public void pagamentoQuitado() {
        assertEquals(StatusDoPagamento.QUITADO, c.pagamentoServico.buscarPorPedido(pedido.id()).status());
    }

    @Quando("o cliente paga {int} reais com cartão usando a chave {string} duas vezes")
    public void pagamentoDuasVezes(int reais, String chave) {
        c.pagamentoServico.abrirPara(pedido.id(), c.pedidoServico.buscar(pedido.id()).total());
        var solicitacao = new SolicitacaoDePagamento(pedido.id(), FormaDePagamento.CARTAO_CREDITO,
                Dinheiro.reais(reais), chave, null, null);
        c.pagamentoServico.pagar(solicitacao);
        c.pagamentoServico.pagar(solicitacao);
    }

    @Então("o cartão foi cobrado {int} vez(es)")
    public void cartaoCobrado(int vezes) {
        assertEquals(vezes, c.gateway.autorizacoes);
    }

    @E("outro cliente paga um pedido com {int} {string} no cartão")
    public void outroClientePaga(int quantidade, String produto) {
        segundoPedido = c.pedidoServico.iniciar(Canal.TOTEM, null);
        c.pedidoServico.adicionarItem(segundoPedido.id(), c.produtoPorNome(produto).id(), quantidade);
        Dinheiro total = c.pedidoServico.buscar(segundoPedido.id()).total();
        ResultadoDoCheckout r = c.checkout.pagar(segundoPedido.id(),
                List.of(parcela(FormaDePagamento.CARTAO_CREDITO, total, null, null)));
        assertEquals(StatusPedido.RECEBIDO, r.pedido().status());
    }

    @Quando("o primeiro cliente paga o pedido com cartão")
    public void primeiroClientePaga() {
        Dinheiro total = c.pedidoServico.buscar(pedido.id()).total();
        c.checkout.pagar(pedido.id(), List.of(parcela(FormaDePagamento.CARTAO_CREDITO, total, null, null)));
    }

    // ------------------------------------------------------------------ caixa

    @E("vendas em dinheiro de {int} reais")
    public void vendasEmDinheiro(int reais) {
        assertEquals(0, reais % 10, "Use valores múltiplos de 10 (o cappuccino custa R$ 10).");
        Pedido venda = c.pedidoServico.iniciar(Canal.BALCAO, null);
        c.pedidoServico.adicionarItem(venda.id(), c.cappuccino.id(), reais / 10);
        c.checkout.pagar(venda.id(), List.of(parcela(FormaDePagamento.DINHEIRO, Dinheiro.reais(reais), null, caixa)));
    }

    @Quando("o operador fecha o caixa com {int} reais na gaveta")
    public void fechaOCaixa(int reais) {
        caixa = c.caixaServico.fechar(caixa.id(), Dinheiro.reais(reais));
    }

    @Então("não há quebra de caixa")
    public void semQuebra() {
        assertTrue(c.caixaServico.buscar(caixa.id()).quebra().isEmpty());
    }

    @Então("a quebra de caixa é de {int} reais e está pendente de justificativa")
    public void quebraPendente(int reais) {
        Caixa atual = c.caixaServico.buscar(caixa.id());
        assertEquals(new BigDecimal(reais).setScale(2), atual.quebra().orElseThrow().diferenca());
        assertTrue(atual.pendenteDeJustificativa());
    }

    @Quando("o gerente justifica a quebra com {string}")
    public void gerenteJustifica(String texto) {
        c.caixaServico.justificarQuebra(caixa.id(), FuncionarioId.novo(), texto);
    }

    @Então("a quebra está justificada")
    public void quebraJustificada() {
        assertFalse(c.caixaServico.buscar(caixa.id()).pendenteDeJustificativa());
    }

    @Quando("o operador faz uma sangria de {int} reais com o motivo {string}")
    public void operadorFazSangria(int reais, String motivo) {
        caixa = c.caixaServico.registrarSangria(caixa.id(), caixa.operadorId(), Dinheiro.reais(reais), motivo);
    }

    @Quando("o gerente desconta {int} reais da folha do operador com o motivo {string}")
    public void gerenteDescontaDaFolha(int reais, String motivo) {
        desconto = c.descontoServico.descontarQuebra(caixa.id(), FuncionarioId.novo(), Dinheiro.reais(reais), motivo);
    }

    @Quando("o gerente tenta descontar {int} reais da folha do operador com o motivo {string}")
    public void gerenteTentaDescontarDaFolha(int reais, String motivo) {
        try {
            desconto = c.descontoServico.descontarQuebra(caixa.id(), FuncionarioId.novo(), Dinheiro.reais(reais), motivo);
        } catch (RegraDeNegocioException e) {
            erro = e;
        }
    }

    @Então("existe um desconto em folha pendente de {int} reais para o operador do caixa")
    public void descontoPendente(int reais) {
        assertNotNull(desconto);
        assertEquals(StatusDoDesconto.PENDENTE, desconto.status());
        assertEquals(Dinheiro.reais(reais), desconto.valor());
        assertEquals(caixa.operadorId(), desconto.operadorId());
    }

    @Então("o desconto em folha é recusado")
    public void descontoRecusado() {
        assertNotNull(erro);
        assertTrue(c.descontoServico.listarTodos().isEmpty());
    }

    // ------------------------------------------------------------------ apoio

    private ParcelaDePagamento parcela(FormaDePagamento forma, Dinheiro valor, ClienteId clienteDaParcela, Caixa caixaDaParcela) {
        return new ParcelaDePagamento(forma, valor, "chave-" + (++chaves), clienteDaParcela,
                caixaDaParcela == null ? null : caixaDaParcela.id());
    }
}
