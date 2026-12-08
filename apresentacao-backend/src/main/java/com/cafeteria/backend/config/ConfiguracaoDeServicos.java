package com.cafeteria.backend.config;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.checkout.CheckoutServico;
import com.cafeteria.backend.adapter.CardapioProdutoAdapter;
import com.cafeteria.backend.simulado.CarteiraDeFidelidadeSimulada;
import com.cafeteria.backend.simulado.EstoqueSimulado;
import com.cafeteria.backend.simulado.GatewayDeCartaoSimulado;
import com.cafeteria.backend.simulado.NotificacaoNoLog;
import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.aplicacao.pagamento.GatewayDeCartaoComNovaTentativa;
import com.cafeteria.aplicacao.pagamento.GatewayDeCartaoComRegistro;
import com.cafeteria.aplicacao.pedido.CardapioComCache;
import com.cafeteria.aplicacao.pagamento.ConsultaFinanceiraServico;
import com.cafeteria.aplicacao.pagamento.DescontoEmFolhaServico;
import com.cafeteria.aplicacao.pagamento.EstrategiaDePagamento;
import com.cafeteria.aplicacao.pagamento.PagamentoComCartao;
import com.cafeteria.aplicacao.pagamento.PagamentoComPontos;
import com.cafeteria.aplicacao.pagamento.PagamentoEmDinheiro;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pagamento.PortaDaCarteiraDeFidelidade;
import com.cafeteria.aplicacao.pagamento.PortaDoGatewayDeCartao;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.repository.DescontoEmFolhaRepository;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;
import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.NotificadorDeStatus;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.pedido.PortaDeEstoque;
import com.cafeteria.aplicacao.pedido.PortaDeNotificacao;
import com.cafeteria.aplicacao.pedido.PublicadorDeStatusDePedido;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.repository.PedidoRepository;
import com.cafeteria.pedido.domain.repository.ProdutoSetorRepository;
import com.cafeteria.pedido.domain.repository.SetorRepository;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.repository.ReservaRepository;
import com.cafeteria.pedido.domain.model.RoteadorDeProducao;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

/**
 * "Raiz de composição": é aqui, e só aqui, que as peças do sistema são ligadas. Os serviços de aplicação e o
 * domínio são classes Java comuns; o Spring só as instancia. Os repositórios (interfaces do domínio) são
 * implementados pelo módulo infraestrutura (persistence) e injetados automaticamente.
 */
@Configuration
public class ConfiguracaoDeServicos {

    // ------------------------------------------------------------------ domínio e infraestrutura básica

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }

    @Bean
    RoteadorDeProducao roteadorDeProducao() {
        return new RoteadorDeProducao();
    }

    @Bean
    PoliticaDeReserva politicaDeReserva() {
        return new PoliticaDeReserva();
    }

    // ------------------------------------------------------------------ portas SIMULADAS (trocar quando os outros contextos existirem)

    @Bean
    PortaDeCardapio portaDeCardapio(CardapioService cardapio, Clock relogio) {
        return new CardapioComCache(new CardapioProdutoAdapter(cardapio), Duration.ofMinutes(1), relogio);
    }

    @Bean
    PortaDeEstoque portaDeEstoque(PortaDeCardapio cardapio) {
        return new EstoqueSimulado(cardapio.listarAtivos());       // F03 Estoque
    }

    @Bean
    PortaDeNotificacao portaDeNotificacao() {
        return new NotificacaoNoLog();      // notificação ao cliente
    }

    @Bean
    PortaDoGatewayDeCartao portaDoGatewayDeCartao() {
        // DECORATORs empilhados: nova tentativa em falha técnica -> registro em log -> gateway (simulado)
        return new GatewayDeCartaoComNovaTentativa(new GatewayDeCartaoComRegistro(new GatewayDeCartaoSimulado()), 2);
    }

    @Bean
    PortaDaCarteiraDeFidelidade portaDaCarteiraDeFidelidade() {
        return new CarteiraDeFidelidadeSimulada(); // F07 Fidelidade
    }

    // ------------------------------------------------------------------ F04: pedido

    @Bean
    PublicadorDeStatusDePedido publicadorDeStatusDePedido(PortaDeNotificacao notificacao) {
        PublicadorDeStatusDePedido publicador = new PublicadorDeStatusDePedido();
        publicador.adicionar(new NotificadorDeStatus(notificacao)); // Observer
        return publicador;
    }

    @Bean
    PedidoServico pedidoServico(PedidoRepository pedidos, EstacaoRepository estacoes, SetorRepository setores,
                                ProdutoSetorRepository vinculos, ReservaRepository reservas,
                                PortaDeCardapio cardapio, PortaDeEstoque estoque, PortaDeNotificacao notificacao,
                                RoteadorDeProducao roteador, PoliticaDeReserva politica,
                                PublicadorDeStatusDePedido publicador, Clock relogio) {
        return new PedidoServico(pedidos, estacoes, setores, vinculos, reservas, cardapio, estoque, notificacao, roteador, politica,
                publicador, relogio);
    }

    @Bean
    EstacaoServico estacaoServico(EstacaoRepository estacoes, SetorRepository setores) {
        return new EstacaoServico(estacoes, setores);
    }

    @Bean
    SetorServico setorServico(SetorRepository setores, ProdutoSetorRepository vinculos) {
        return new SetorServico(setores, vinculos);
    }

    // ------------------------------------------------------------------ F06: pagamento e caixa

    @Bean
    EstrategiaDePagamento pagamentoEmDinheiro() {
        return new PagamentoEmDinheiro();
    }

    @Bean
    EstrategiaDePagamento pagamentoComCartao(PortaDoGatewayDeCartao gateway) {
        return new PagamentoComCartao(gateway);
    }

    @Bean
    EstrategiaDePagamento pagamentoComPontos(PortaDaCarteiraDeFidelidade carteira) {
        return new PagamentoComPontos(carteira);
    }

    @Bean
    CaixaServico caixaServico(CaixaRepository caixas, Clock relogio) {
        return new CaixaServico(caixas, relogio);
    }

    @Bean
    DescontoEmFolhaServico descontoEmFolhaServico(DescontoEmFolhaRepository descontos, CaixaRepository caixas,
                                                  Clock relogio) {
        return new DescontoEmFolhaServico(descontos, caixas, relogio);
    }

    @Bean
    PagamentoServico pagamentoServico(PagamentoRepository pagamentos, List<EstrategiaDePagamento> estrategias,
                                      CaixaServico caixa, Clock relogio) {
        return new PagamentoServico(pagamentos, estrategias, caixa, relogio);
    }

    @Bean
    ConsultaFinanceiraServico consultaFinanceiraServico(PagamentoRepository pagamentos, CaixaRepository caixas) {
        return new ConsultaFinanceiraServico(pagamentos, caixas);
    }

    // ------------------------------------------------------------------ processos que cruzam os dois contextos

    @Bean
    CheckoutServico checkoutServico(PedidoServico pedidos, PagamentoServico pagamentos) {
        return new CheckoutServico(pedidos, pagamentos);
    }

    @Bean
    CancelamentoServico cancelamentoServico(PedidoServico pedidos, PagamentoServico pagamentos) {
        return new CancelamentoServico(pedidos, pagamentos);
    }
}
