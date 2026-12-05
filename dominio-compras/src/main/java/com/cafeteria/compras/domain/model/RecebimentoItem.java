package com.cafeteria.compras.domain.model;

import java.time.LocalDate;

/**
 * Dados da nota fiscal para um item recebido: validade do lote e,
 * opcionalmente, o codigo do lote do fabricante (se vazio, o sistema gera um).
 */
public record RecebimentoItem(String codigoInsumo, String codigoLote, LocalDate dataValidade) {
}
