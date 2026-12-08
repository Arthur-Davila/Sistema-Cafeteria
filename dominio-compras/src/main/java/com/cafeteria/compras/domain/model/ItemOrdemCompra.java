package com.cafeteria.compras.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Item de uma ordem de compra. O insumo e referenciado pelo codigo do contexto de Estoque
 * (nome e unidade vao junto para criar o lote no recebimento).
 * Codigo do lote e validade so sao preenchidos quando a mercadoria chega.
 */
public class ItemOrdemCompra {

    private final String codigoInsumo;
    private final String nomeInsumo;
    private final String unidadeMedida;
    private final BigDecimal quantidade;
    private final BigDecimal precoUnitario;
    private String codigoLote;
    private LocalDate dataValidade;

    public ItemOrdemCompra(String codigoInsumo, String nomeInsumo, String unidadeMedida,
                           BigDecimal quantidade, BigDecimal precoUnitario) {
        this(codigoInsumo, nomeInsumo, unidadeMedida, quantidade, precoUnitario, null, null);
    }

    public static ItemOrdemCompra restaurar(String codigoInsumo, String nomeInsumo, String unidadeMedida,
                                            BigDecimal quantidade, BigDecimal precoUnitario,
                                            String codigoLote, LocalDate dataValidade) {
        return new ItemOrdemCompra(codigoInsumo, nomeInsumo, unidadeMedida, quantidade,
                precoUnitario, codigoLote, dataValidade);
    }

    private ItemOrdemCompra(String codigoInsumo, String nomeInsumo, String unidadeMedida,
                            BigDecimal quantidade, BigDecimal precoUnitario,
                            String codigoLote, LocalDate dataValidade) {
        this.codigoInsumo = exigirTexto(codigoInsumo, "codigo do insumo");
        this.nomeInsumo = exigirTexto(nomeInsumo, "nome do insumo");
        this.unidadeMedida = exigirTexto(unidadeMedida, "unidade de medida");
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new IllegalArgumentException("quantidade do item deve ser maior que zero");
        }
        if (precoUnitario == null || precoUnitario.signum() < 0) {
            throw new IllegalArgumentException("preco unitario nao pode ser negativo");
        }
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.codigoLote = codigoLote;
        this.dataValidade = dataValidade;
    }

    void registrarRecebimento(String codigoLote, LocalDate dataValidade) {
        this.codigoLote = exigirTexto(codigoLote, "codigo do lote");
        this.dataValidade = dataValidade;
    }

    public BigDecimal getValorTotal() {
        return quantidade.multiply(precoUnitario);
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    public String getCodigoInsumo() {
        return codigoInsumo;
    }

    public String getNomeInsumo() {
        return nomeInsumo;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public String getCodigoLote() {
        return codigoLote;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }
}
