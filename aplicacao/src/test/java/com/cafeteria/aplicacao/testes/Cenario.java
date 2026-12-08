package com.cafeteria.aplicacao.testes;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.checkout.CheckoutServico;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.aplicacao.pagamento.DescontoEmFolhaServico;
import com.cafeteria.aplicacao.pagamento.PagamentoComCartao;
import com.cafeteria.aplicacao.pagamento.PagamentoComPontos;
import com.cafeteria.aplicacao.pagamento.PagamentoEmDinheiro;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.NotificadorDeStatus;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.pedido.PublicadorDeStatusDePedido;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.model.RoteadorDeProducao;
import com.cafeteria.pedido.domain.model.SetorDeProducao;

import java.time.Instant;
import java.util.List;

/**
 * Monta o sistema inteiro (serviços + repositórios em memória + portas falsas) para os testes JUnit e para
 * os passos do Cucumber. Mesmo desenho da configuração real, só que sem Spring e sem banco.
 */
public class Cenario {

    public final RelogioMutavel relogio = new RelogioMutavel(Instant.parse("2026-11-30T10:00:00Z"));

    public final RepositoriosEmMemoria.Pedidos pedidos = new RepositoriosEmMemoria.Pedidos();
    public final RepositoriosEmMemoria.Estacoes estacoes = new RepositoriosEmMemoria.Estacoes();
    public final RepositoriosEmMemoria.Setores setores = new RepositoriosEmMemoria.Setores();
    public final RepositoriosEmMemoria.ProdutosPorSetor produtosPorSetor = new RepositoriosEmMemoria.ProdutosPorSetor();
    public final RepositoriosEmMemoria.Reservas reservas = new RepositoriosEmMemoria.Reservas();
    public final RepositoriosEmMemoria.Pagamentos pagamentos = new RepositoriosEmMemoria.Pagamentos();
    public final RepositoriosEmMemoria.Caixas caixas = new RepositoriosEmMemoria.Caixas();
    public final RepositoriosEmMemoria.Descontos descontos = new RepositoriosEmMemoria.Descontos();

    public final PortasFalsas.Cardapio cardapio = new PortasFalsas.Cardapio();
    public final PortasFalsas.Estoque estoque = new PortasFalsas.Estoque();
    public final PortasFalsas.Notificacao notificacao = new PortasFalsas.Notificacao();
    public final PortasFalsas.GatewayDeCartao gateway = new PortasFalsas.GatewayDeCartao();
    public final PortasFalsas.CarteiraDeFidelidade carteira = new PortasFalsas.CarteiraDeFidelidade();

    public final PedidoServico pedidoServico;
    public final EstacaoServico estacaoServico;
    public final SetorServico setorServico;
    public final CaixaServico caixaServico;
    public final DescontoEmFolhaServico descontoServico;
    public final PagamentoServico pagamentoServico;
    public final CheckoutServico checkout;
    public final CancelamentoServico cancelamento;

    public final SetorDeProducao setorBar;
    public final SetorDeProducao setorCozinha;
    public final EstacaoDeProducao bar;
    public final EstacaoDeProducao cozinha;

    // produtos de exemplo: cappuccino R$ 10 (3 min), pão de queijo R$ 5 (4 min), croissant R$ 10 (2 min)
    // (os produtos são ligados aos setores no construtor, depois que os setores existem)
    public final ProdutoDoCardapio cappuccino = produto("Cappuccino", 10, 3, 50);
    public final ProdutoDoCardapio paoDeQueijo = produto("Pão de queijo", 5, 4, 50);
    public final ProdutoDoCardapio croissant = produto("Croissant", 10, 2, 1);

    private final List<ProdutoDoCardapio> extras = new java.util.ArrayList<>();

    /** Produto novo no cardápio que AINDA NÃO foi ligado a nenhum setor de produção (F04.4). */
    public ProdutoDoCardapio novoProdutoSemSetor(String nome, int preco, int minutos) {
        ProdutoDoCardapio produto = produto(nome, preco, minutos, 10);
        extras.add(produto);
        return produto;
    }

    public ProdutoDoCardapio produtoPorNome(String nome) {
        List<ProdutoDoCardapio> todos = new java.util.ArrayList<>(List.of(cappuccino, paoDeQueijo, croissant));
        todos.addAll(extras);
        return todos.stream()
                .filter(p -> p.nome().equalsIgnoreCase(nome)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto de exemplo desconhecido: " + nome));
    }

    public Cenario() {
        PublicadorDeStatusDePedido publicador = new PublicadorDeStatusDePedido();
        publicador.adicionar(new NotificadorDeStatus(notificacao));

        pedidoServico = new PedidoServico(pedidos, estacoes, setores, produtosPorSetor, reservas, cardapio, estoque, notificacao,
                new RoteadorDeProducao(), new PoliticaDeReserva(), publicador, relogio);
        estacaoServico = new EstacaoServico(estacoes, setores);
        setorServico = new SetorServico(setores, produtosPorSetor);
        caixaServico = new CaixaServico(caixas, relogio);
        descontoServico = new DescontoEmFolhaServico(descontos, caixas, relogio);
        pagamentoServico = new PagamentoServico(pagamentos,
                List.of(new PagamentoEmDinheiro(), new PagamentoComCartao(gateway), new PagamentoComPontos(carteira)),
                caixaServico, relogio);
        checkout = new CheckoutServico(pedidoServico, pagamentoServico);
        cancelamento = new CancelamentoServico(pedidoServico, pagamentoServico);

        setorBar = setorServico.cadastrar("Bar");
        setorCozinha = setorServico.cadastrar("Cozinha");
        bar = estacaoServico.cadastrar("Bar", setorBar.id());
        cozinha = estacaoServico.cadastrar("Cozinha", setorCozinha.id());
        setorServico.vincularProduto(cappuccino.id(), setorBar.id());
        setorServico.vincularProduto(paoDeQueijo.id(), setorCozinha.id());
        setorServico.vincularProduto(croissant.id(), setorCozinha.id());
    }

    private ProdutoDoCardapio produto(String nome, int preco, int minutos, int quantidadeEmEstoque) {
        Long promocaoProdutoId = nome.equals("Cappuccino") ? 1L
                : nome.equals("P\u00e3o de queijo") ? 2L
                : nome.equals("Croissant") ? 3L
                : 100L + Math.abs((long) nome.hashCode());

        String categoria = nome.equals("Cappuccino") ? "bebidas" : "salgados";

        ProdutoDoCardapio produto = new ProdutoDoCardapio(
                ProdutoId.novo(), nome, Dinheiro.reais(preco), minutos,
                true, promocaoProdutoId, categoria);
        cardapio.adicionar(produto);
        estoque.definir(produto.id(), quantidadeEmEstoque);
        return produto;
    }
}
