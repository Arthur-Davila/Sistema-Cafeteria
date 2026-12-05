package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.compras.domain.model.ItemOrdemCompra;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public class ItemOrdemCompraEmbeddable {

    @Column(name = "codigo_insumo", nullable = false, length = 120)
    private String codigoInsumo;

    @Column(name = "nome_insumo", nullable = false, length = 200)
    private String nomeInsumo;

    @Column(name = "unidade_medida", nullable = false, length = 30)
    private String unidadeMedida;

    @Column(name = "quantidade", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "preco_unitario", nullable = false, precision = 19, scale = 2)
    private BigDecimal precoUnitario;

    @Column(name = "codigo_lote", length = 120)
    private String codigoLote;

    @Column(name = "data_validade")
    private LocalDate dataValidade;

    protected ItemOrdemCompraEmbeddable() {
    }

    static ItemOrdemCompraEmbeddable de(ItemOrdemCompra item) {
        ItemOrdemCompraEmbeddable e = new ItemOrdemCompraEmbeddable();
        e.codigoInsumo = item.getCodigoInsumo();
        e.nomeInsumo = item.getNomeInsumo();
        e.unidadeMedida = item.getUnidadeMedida();
        e.quantidade = item.getQuantidade();
        e.precoUnitario = item.getPrecoUnitario();
        e.codigoLote = item.getCodigoLote();
        e.dataValidade = item.getDataValidade();
        return e;
    }

    ItemOrdemCompra paraDominio() {
        return ItemOrdemCompra.restaurar(codigoInsumo, nomeInsumo, unidadeMedida, quantidade,
                precoUnitario, codigoLote, dataValidade);
    }
}
