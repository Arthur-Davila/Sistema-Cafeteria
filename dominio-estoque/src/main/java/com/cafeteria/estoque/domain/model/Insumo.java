package com.cafeteria.estoque.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "insumo")
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;

    private String nome;

    @Enumerated(EnumType.STRING)
    private UnidadeMedida unidadeMedida;

    private BigDecimal quantidadeEstoque;

    private LocalDateTime dataCadastro;

    private BigDecimal quantidadeMinima;

    protected Insumo() {
    }

    public Insumo(String codigo, String nome, UnidadeMedida unidadeMedida) {
        this.codigo = exigirTexto(codigo, "codigo");
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("unidadeMedida nao pode ser nula");
        }
        this.unidadeMedida = unidadeMedida;
    }

    public Insumo(String nome, UnidadeMedida unidadeMedida, BigDecimal quantidadeEstoque, BigDecimal quantidadeMinima) {
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("unidadeMedida nao pode ser nula");
        }
        this.unidadeMedida = unidadeMedida;
        this.quantidadeEstoque = quantidadeEstoque;
        this.dataCadastro = LocalDateTime.now();
        this.quantidadeMinima = quantidadeMinima;
    }

    public String getCodigo() {
        return codigo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public BigDecimal getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
    public BigDecimal getQuantidadeMinima() {
        return quantidadeMinima;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setUnidadeMedida(UnidadeMedida unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public void setQuantidadeEstoque(BigDecimal quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void setQuantidadeMinima(BigDecimal quantidadeMinima) {
        this.quantidadeMinima = quantidadeMinima;
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }
}