package com.cafeteria.pedido.domain.model;

import java.time.Instant;

/** Linha do histórico de status do pedido (base da linha do tempo exibida ao cliente). */
public record RegistroDeStatus(StatusPedido status, Instant em, String observacao) {
}
