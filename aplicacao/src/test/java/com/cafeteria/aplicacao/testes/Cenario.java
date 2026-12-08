package com.cafeteria.aplicacao.testes;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.checkout.CheckoutServico;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.aplicacao.pagamento.PagamentoComCartao;
import com.cafeteria.aplicacao.pagamento.PagamentoComPontos;
import com.cafeteria.aplicacao.pagamento.PagamentoEmDinheiro;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.NotificadorDeStatus;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.pedido.PublicadorDeStatusDePedido;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.model.RoteadorDeProducao;
import com.cafeteria.pedido.domain.model.TipoEstacao;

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
    public final RepositoriosEmMemoria.Reservas reservas = new RepositoriosEmMemoria.Reservas();
    public final RepositoriosEmMemoria.Pagamentos pagamentos = new RepositoriosEmMemoria.Pagamentos();
    public final RepositoriosEmMemoria.Caixas caixas = new RepositoriosEmMemoria.Caixas();

    public final PortasFalsas.Cardapio cardapio = new PortasFalsas.Cardapio();
    public final PortasFalsas.Estoque estoque = new PortasFalsas.Estoque();
    public final PortasFalsas.Notificacao notificacao = new PortasFalsas.Notificacao();
    public final PortasFalsas.GatewayDeCartao gateway = new PortasFalsas.GatewayDeCartao();
    public final PortasFalsas.CarteiraDeFidelidade carteira = new PortasFalsas.CarteiraDeFidelidade();

    public final PedidoServico pedidoServico;
    public final EstacaoServico estacaoServico;
    public final CaixaServico caixaServico;
    public final PagamentoServico pagamentoServico;
    public final CheckoutServico checkout;
    public final CancelamentoServico cancelamento;

    public final EstacaoDeProducao bar;
    public final EstacaoDeProducao cozinha;

    // produtos de exemplo: cappuccino R$ 10 (3 min), pão de queijo R$ 5 (4 min), croissant R$ 10 (2 min)
    public final ProdutoDoCardapio cappuccino = produto("Cappuccino", 10, 3, TipoEstacao.BAR, 50);
    public final ProdutoDoCardapio paoDeQueijo = produto("Pão de queijo", 5, 4, TipoEstacao.COZINHA, 50);
    public final ProdutoDoCardapio croissant = produto("Croissant", 10, 2, TipoEstacao.COZINHA, 1);

    public ProdutoDoCardapio produtoPorNome(String nome) {
        return List.of(cappuccino, paoDeQueijo, croissant).stream()
                .filter(p -> p.nome().equalsIgnoreCase(nome)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto de exemplo desconhecido: " + nome));
    }

    public Cenario() {
        PublicadorDeStatusDePedido publicador = new PublicadorDeStatusDePedido();
        publicador.adicionar(new NotificadorDeStatus(notificacao));

        pedidoServico = new PedidoServico(pedidos, estacoes, reservas, cardapio, estoque, notificacao,
                new RoteadorDeProducao(), new PoliticaDeReserva(), publicador, relogio);
        estacaoServico = new EstacaoServico(estacoes);
        caixaServico = new CaixaServico(caixas, relogio);
        pagamentoServico = new PagamentoServico(pagamentos,
                List.of(new PagamentoEmDinheiro(), new PagamentoComCartao(gateway), new PagamentoComPontos(carteira)),
                caixaServico, relogio);
        checkout = new CheckoutServico(pedidoServico, pagamentoServico);
        cancelamento = new CancelamentoServico(pedidoServico, pagamentoServico);

        bar = estacaoServico.cadastrar("Bar", TipoEstacao.BAR);
        cozinha = estacaoServico.cadastrar("Cozinha", TipoEstacao.COZINHA);
    }

    private ProdutoDoCardapio produto(String nome, int preco, int minutos, TipoEstacao estacao, int quantidadeEmEstoque) {
        Long promocaoProdutoId = nome.equals("Cappuccino") ? 1L
                : nome.equals("Pão de queijo") ? 2L : 3L;
        String categoria = estacao == TipoEstacao.BAR ? "bebidas" : "salgados";
        ProdutoDoCardapio produto = new ProdutoDoCardapio(
                ProdutoId.novo(), nome, Dinheiro.reais(preco), minutos, estacao, true,
                promocaoProdutoId, categoria);
        cardapio.adicionar(produto);
        estoque.definir(produto.id(), quantidadeEmEstoque);
        return produto;
    }
}
