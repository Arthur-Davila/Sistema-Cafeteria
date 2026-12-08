package com.cafeteria.infraestrutura.persistence.pedido;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** Vínculo produto → setor produtivo. A chave é o próprio produto: ele só tem um setor. */
@Entity
@Table(name = "produto_setor")
public class ProdutoSetorJpa {

    @Id
    private UUID produtoId;

    @Column(nullable = false)
    private UUID setorId;

    protected ProdutoSetorJpa() {
    }

    public ProdutoSetorJpa(UUID produtoId, UUID setorId) {
        this.produtoId = produtoId;
        this.setorId = setorId;
    }

    public UUID getProdutoId() {
        return produtoId;
    }

    public UUID getSetorId() {
        return setorId;
    }
}
