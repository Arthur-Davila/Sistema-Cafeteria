package com.cafeteria.cardapio.domain.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_ficha_tecnica")
public class ItemFichaTecnica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "insumo_id", nullable = false)
    private Long insumoId;

    @Column(nullable = false)
    private Double quantidade;

    public ItemFichaTecnica() {}

    public ItemFichaTecnica(Long insumoId, Double quantidade) {
        if (insumoId == null) {
            throw new IllegalArgumentException("O insumo da ficha técnica é obrigatório.");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade do insumo deve ser maior que zero.");
        }
        this.insumoId = insumoId;
        this.quantidade = quantidade;
    }

    public Long getId() { return id; }
    public Long getInsumoId() { return insumoId; }
    public Double getQuantidade() { return quantidade; }
}