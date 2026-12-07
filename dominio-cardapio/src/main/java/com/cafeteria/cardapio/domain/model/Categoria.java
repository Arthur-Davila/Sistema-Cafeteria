package com.cafeteria.cardapio.domain.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    private String descricao;

    public Categoria() {}

    public Categoria(String nome, String descricao) {
        atualizar(nome, descricao);
    }

    public void atualizar(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        if (nome.trim().length() > 60) {
            throw new IllegalArgumentException("O nome da categoria deve ter no máximo 60 caracteres.");
        }
        this.nome = nome.trim();
        this.descricao = descricao != null ? descricao.trim() : null;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
}