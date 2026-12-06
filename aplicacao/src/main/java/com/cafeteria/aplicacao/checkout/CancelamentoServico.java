package com.cafeteria.aplicacao.checkout;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cancelamento (RN3 do F04) com estorno do pagamento (RN4 do F06). A decisão de cancelar na hora ou
 * pedir aprovação é do domínio (Pedido); aqui só se aciona o estorno quando o pedido de fato foi cancelado.
 */
@Transactional
public class CancelamentoServico {

    private final PedidoServico pedidos;
    private final PagamentoServico pagamentos;

    public CancelamentoServico(PedidoServico pedidos, PagamentoServico pagamentos) {
        this.pedidos = pedidos;
        this.pagamentos = pagamentos;
    }

    /** Pedido AGUARDANDO/RECEBIDO: cancela e estorna. EM_PREPARO: fica pendente do gerente. */
    public Pedido solicitar(PedidoId pedidoId) {
        return estornarSeCancelado(pedidos.solicitarCancelamento(pedidoId));
    }

    public Pedido aprovar(PedidoId pedidoId, FuncionarioId gerente) {
        return estornarSeCancelado(pedidos.aprovarCancelamento(pedidoId, gerente));
    }

    public Pedido negar(PedidoId pedidoId) {
        return pedidos.negarCancelamento(pedidoId);
    }

    private Pedido estornarSeCancelado(Pedido pedido) {
        if (pedido.status() == StatusPedido.CANCELADO) {
            pagamentos.estornarSeExistir(pedido.id());
        }
        return pedido;
    }
}
