package com.cafeteria.aplicacao.checkout;

import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pedido.domain.model.Pedido;

public record ResultadoDoCheckout(SituacaoDoCheckout situacao, Pedido pedido, Pagamento pagamento,
                                  String mensagem) {
}
