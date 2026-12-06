package com.cafeteria.promocoes.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "itens_carrinho")
public class ItemCarrinho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long produtoId;
    private String nome;
    private String categoria;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitario;
    private int quantidade;

    @ManyToOne
    @JoinColumn(name = "carrinho_id")
    private Carrinho carrinho;

    protected ItemCarrinho() {
    }

    public ItemCarrinho(Long produtoId, String nome, String categoria, BigDecimal precoUnitario, int quantidade) {
        if (produtoId == null) throw new IllegalArgumentException("produtoId nao pode ser nulo");
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("nome nao pode ser vazio");
        if (precoUnitario == null || precoUnitario.signum() <= 0) throw new IllegalArgumentException("preco invalido");
        if (quantidade <= 0) throw new IllegalArgumentException("quantidade deve ser maior que zero");
        this.produtoId = produtoId;
        this.nome = nome.trim();
        this.categoria = categoria == null ? "" : categoria.trim();
        this.precoUnitario = precoUnitario.setScale(2, java.math.RoundingMode.HALF_UP);
        this.quantidade = quantidade;
    }

    public void vincular(Carrinho carrinho) { this.carrinho = carrinho; }
    public Long getId() { return id; }
    public Long getProdutoId() { return produtoId; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public int getQuantidade() { return quantidade; }
}
