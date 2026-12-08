package com.cafeteria.aplicacao.checkout;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pagamento.ResultadoDoPagamento;
import com.cafeteria.aplicacao.pagamento.SolicitacaoDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.aplicacao.pedido.ItemIndisponivelException;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Processo que atravessa dois contextos: cobra as parcelas (F06) e, quitado o pagamento, confirma o
 * pedido (F04). Se um item esgotar entre o carrinho e a confirmação, estorna tudo e cancela (RN4 do F06).
 */
@Transactional
public class CheckoutServico {

    private final PedidoServico pedidos;
    private final PagamentoServico pagamentos;

    public CheckoutServico(PedidoServico pedidos, PagamentoServico pagamentos) {
        this.pedidos = pedidos;
        this.pagamentos = pagamentos;
    }

    public ResultadoDoCheckout pagar(PedidoId pedidoId, List<ParcelaDePagamento> parcelas) {
        Pedido pedido = pedidos.buscar(pedidoId);
        if (pedido.status() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException("O pedido não está aguardando pagamento (status " + pedido.status() + ").");
        }
        if (pedido.total().ehZero()) {
            try {
                pedido = pedidos.confirmarPagamento(pedidoId);
                return new ResultadoDoCheckout(
                        SituacaoDoCheckout.CONFIRMADO, pedido, null, "Pedido recebido; o desconto cobriu o total.");
            } catch (ItemIndisponivelException e) {
                pedido = pedidos.cancelarPorSistema(pedidoId, "Item esgotado: " + e.nomeProduto());
                return new ResultadoDoCheckout(
                        SituacaoDoCheckout.ESTORNADO_POR_FALTA_DE_ESTOQUE, pedido, null,
                        e.getMessage() + " O pedido foi cancelado sem cobrança.");
            }
        }
        Pagamento pagamento = pagamentos.abrirPara(pedidoId, pedido.total());

        for (ParcelaDePagamento parcela : parcelas) {
            ResultadoDoPagamento resultado = pagamentos.pagar(new SolicitacaoDePagamento(pedidoId, parcela.forma(),
                    parcela.valor(), parcela.chaveDeIdempotencia(), parcela.clienteId(), parcela.caixaId()));
            pagamento = resultado.pagamento();
            if (!resultado.aprovada()) {
                return new ResultadoDoCheckout(SituacaoDoCheckout.TRANSACAO_RECUSADA, pedido, pagamento,
                        "Pagamento recusado (" + parcela.forma() + "). Tente outra forma de pagamento.");
            }
        }

        if (!pagamento.quitado()) {
            return new ResultadoDoCheckout(SituacaoDoCheckout.PAGAMENTO_PENDENTE, pedido, pagamento,
                    "Falta pagar " + pagamento.valorRestante() + ".");
        }

        try {
            pedido = pedidos.confirmarPagamento(pedidoId);
            return new ResultadoDoCheckout(SituacaoDoCheckout.CONFIRMADO, pedido, pagamento, "Pedido recebido!");
        } catch (ItemIndisponivelException e) {
            Pagamento estornado = pagamentos.estornarSeExistir(pedidoId).orElse(pagamento);
            pedido = pedidos.cancelarPorSistema(pedidoId, "Item esgotado: " + e.nomeProduto());
            return new ResultadoDoCheckout(SituacaoDoCheckout.ESTORNADO_POR_FALTA_DE_ESTOQUE, pedido, estornado,
                    e.getMessage() + " O valor pago foi estornado.");
        }
    }
}
