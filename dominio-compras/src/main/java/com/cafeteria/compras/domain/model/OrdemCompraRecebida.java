package com.cafeteria.compras.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Evento de dominio: a mercadoria de uma ordem de compra chegou.
 * Quem precisa reagir (ex.: o Estoque, para criar os lotes - F10 RN1) observa este evento.
 */
public record OrdemCompraRecebida(
        String ordemId,
        String fornecedorId,
        String recebidaPor,
        LocalDate dataRecebimento,
        List<ItemRecebido> itens) {

    public OrdemCompraRecebida {
        itens = List.copyOf(itens);
    }

    public record ItemRecebido(
            String codigoInsumo,
            String nomeInsumo,
            String unidadeMedida,
            BigDecimal quantidade,
            String codigoLote,
            LocalDate dataValidade) {
    }
}
