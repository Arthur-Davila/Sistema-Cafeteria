package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;

import java.time.Instant;

/** Entrada de dinheiro em espécie no caixa (base da conciliação, RN3 do F06). */
public record MovimentoDeCaixa(PedidoId pedidoId, Dinheiro valor, Instant em) {
}
