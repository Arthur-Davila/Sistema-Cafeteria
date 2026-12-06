package com.cafeteria.aplicacao.checkout;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;

/** Uma das formas escolhidas pelo cliente no split (ex.: R$ 20,00 no cartão). */
public record ParcelaDePagamento(FormaDePagamento forma, Dinheiro valor, String chaveDeIdempotencia,
                                 ClienteId clienteId, CaixaId caixaId) {
}
