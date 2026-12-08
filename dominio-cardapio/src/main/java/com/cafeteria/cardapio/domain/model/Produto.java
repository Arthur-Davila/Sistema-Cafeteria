package com.cafeteria.cardapio.domain.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nome;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false)
    private Double preco;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "tempo_preparo_minutos", nullable = false)
    private Integer tempoPreparoMinutos;

    @Column(nullable = false)
    private Boolean ativo = false;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id", nullable = false)
    private List<ItemFichaTecnica> fichaTecnica = new ArrayList<>();

    public Produto() {
    }

    public Produto(String nome, String descricao, Double preco, Categoria categoria, Integer tempoPreparoMinutos) {
        validarDadosBasicos(nome, preco, categoria, tempoPreparoMinutos);
        this.nome = nome.trim();
        this.descricao = descricao != null ? descricao.trim() : null;
        this.preco = preco;
        this.categoria = categoria;
        this.tempoPreparoMinutos = tempoPreparoMinutos;
        this.ativo = false;
    }

    public void editar(String nome, String descricao, Double preco, Categoria categoria, Integer tempoPreparoMinutos) {
        validarDadosBasicos(nome, preco, categoria, tempoPreparoMinutos);
        this.nome = nome.trim();
        this.descricao = descricao != null ? descricao.trim() : null;
        this.preco = preco;
        this.categoria = categoria;
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    public void definirFichaTecnica(List<ItemFichaTecnica> itens) {
        this.fichaTecnica.clear();
        if (itens != null) {
            this.fichaTecnica.addAll(itens);
        }
        if (this.fichaTecnica.isEmpty()) {
            this.ativo = false;
        }
    }

    public void ativar() {
        if (!possuiFichaTecnicaValida()) {
            throw new IllegalStateException("RN4: Produto só pode ser ativado se possuir ficha técnica com pelo menos 1 insumo.");
        }
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public boolean possuiFichaTecnicaValida() {
        return this.fichaTecnica != null && !this.fichaTecnica.isEmpty();
    }

    public Double obterPrecoCongeladoParaPedido() {
        if (!Boolean.TRUE.equals(this.ativo)) {
            throw new IllegalStateException("Não é possível incluir um produto inativo em um pedido.");
        }
        return this.preco;
    }

    private void validarDadosBasicos(String nome, Double preco, Categoria categoria, Integer tempoPreparoMinutos) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("RN1: O nome do produto é obrigatório.");
        }
        if (nome.trim().length() > 60) {
            throw new IllegalArgumentException("RN1: O nome do produto deve ter no máximo 60 caracteres.");
        }
        if (preco == null || preco <= 0.0) {
            throw new IllegalArgumentException("RN2: O preço do produto deve ser maior que R$ 0,00.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("A categoria do produto é obrigatória.");
        }
        if (tempoPreparoMinutos == null || tempoPreparoMinutos < 0) {
            throw new IllegalArgumentException("O tempo de preparo deve ser zero ou positivo.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public Double getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Integer getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public List<ItemFichaTecnica> getFichaTecnica() {
        return Collections.unmodifiableList(fichaTecnica);
    }
}