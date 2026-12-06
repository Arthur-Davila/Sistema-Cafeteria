package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;

/**
 * Pedido de cobrança de UMA parcela. A chave de idempotência deve ser gerada pela tela ao abrir o
 * checkout e reaproveitada em reenvios (duplo clique, falha de rede).
 *
 * @param clienteId necessário só para pagar com pontos
 * @param caixaId   necessário só para pagar em dinheiro (para a conciliação do caixa)
 */
public record SolicitacaoDePagamento(PedidoId pedidoId, FormaDePagamento forma, Dinheiro valor,
                                     String chaveDeIdempotencia, ClienteId clienteId, CaixaId caixaId) {
}
