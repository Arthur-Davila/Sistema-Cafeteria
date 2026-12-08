package com.cafeteria.aplicacao.promocoes.service;

import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.promocoes.model.ResultadoCarrinho;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoPromocaoServico {
    private final PedidoServico pedidos;
    private final PortaDeCardapio cardapio;
    private final PromocaoService promocoes;
    private final PagamentoServico pagamentos;

    public PedidoPromocaoServico(
            PedidoServico pedidos, PortaDeCardapio cardapio, PromocaoService promocoes, PagamentoServico pagamentos) {
        this.pedidos = pedidos;
        this.cardapio = cardapio;
        this.promocoes = promocoes;
        this.pagamentos = pagamentos;
    }

    @Transactional
    public ResultadoCarrinho cotar(PedidoId pedidoId, String cpf) {
        garantirSemPagamento(pedidoId);
        Pedido pedido = obterPedidoAberto(pedidoId);
        sincronizarCarrinho(pedido, cpf);
        return aplicarResultado(pedidoId, promocoes.calcular(idCarrinho(pedidoId)));
    }

    @Transactional
    public ResultadoCarrinho aplicarCupom(PedidoId pedidoId, String cpf, String codigo) {
        garantirSemPagamento(pedidoId);
        Pedido pedido = obterPedidoAberto(pedidoId);
        sincronizarCarrinho(pedido, cpf);
        ResultadoCarrinho resultado = promocoes.aplicarCupom(idCarrinho(pedidoId), codigo);
        promocoes.validarCupomParaCheckout(idCarrinho(pedidoId));
        return aplicarResultado(pedidoId, resultado);
    }

    @Transactional
    public ResultadoCarrinho removerCupom(PedidoId pedidoId) {
        garantirSemPagamento(pedidoId);
        Pedido pedido = obterPedidoAberto(pedidoId);
        sincronizarCarrinho(pedido, null);
        return aplicarResultado(pedidoId, promocoes.removerCupom(idCarrinho(pedidoId)));
    }

    @Transactional
    public ResultadoCarrinho recalcularParaPagamento(PedidoId pedidoId) {
        garantirSemPagamento(pedidoId);
        Pedido pedido = obterPedidoAberto(pedidoId);
        sincronizarCarrinho(pedido, null);
        ResultadoCarrinho resultado = promocoes.calcular(idCarrinho(pedidoId));
        promocoes.validarCupomParaCheckout(idCarrinho(pedidoId));
        return aplicarResultado(pedidoId, resultado);
    }

    @Transactional
    public void registrarUsoDoCupom(PedidoId pedidoId) {
        promocoes.finalizar(idCarrinho(pedidoId));
    }

    private void sincronizarCarrinho(Pedido pedido, String cpf) {
        List<PromocaoService.ItemCarrinhoRequest> itens = pedido.itens().stream()
                .map(item -> {
                    ProdutoDoCardapio produto = cardapio.buscar(item.produtoId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "O produto do pedido não foi encontrado no catálogo de promoções."));
                    Long promocaoProdutoId = produto.promocaoProdutoId();
                    if (promocaoProdutoId == null) {
                        throw new IllegalStateException(
                                "O produto do pedido não está vinculado ao catálogo de promoções.");
                    }
                    return new PromocaoService.ItemCarrinhoRequest(
                            promocaoProdutoId, item.nomeProduto(), produto.categoria(),
                            item.precoUnitario().valor(), item.quantidade());
                })
                .toList();
        promocoes.sincronizarCarrinhoPedido(idCarrinho(pedido.id()), cpf, itens);
    }

    private ResultadoCarrinho aplicarResultado(PedidoId pedidoId, ResultadoCarrinho resultado) {
        BigDecimal descontoTotal = resultado.descontosCampanhas().add(resultado.descontoCupom());
        pedidos.aplicarDescontoPromocional(pedidoId, new Dinheiro(descontoTotal));
        return resultado;
    }

    private Pedido obterPedidoAberto(PedidoId pedidoId) {
        Pedido pedido = pedidos.buscar(pedidoId);
        if (pedido.status() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException("Promoções só podem ser aplicadas antes do pagamento.");
        }
        if (pedido.itens().isEmpty()) {
            throw new IllegalStateException("Adicione produtos ao pedido antes de calcular promoções.");
        }
        return pedido;
    }

    private void garantirSemPagamento(PedidoId pedidoId) {
        if (pagamentos.existeParaPedido(pedidoId)) {
            throw new IllegalStateException("As promoções não podem ser alteradas depois do início do pagamento.");
        }
    }

    private String idCarrinho(PedidoId pedidoId) {
        return pedidoId.valor().toString();
    }
}
