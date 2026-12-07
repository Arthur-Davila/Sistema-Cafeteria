package com.cafeteria.estoque.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "insumo")
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;

    @Column(nullable = false, unique = true)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnidadeMedida unidadeMedida;

    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;

    private LocalDateTime dataCadastro;

    private BigDecimal quantidadeMinima = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean ativo = true;

    protected Insumo() {
    }

    public Insumo(String codigo, String nome, UnidadeMedida unidadeMedida) {
        this.codigo = exigirTexto(codigo, "codigo");
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("unidadeMedida nao pode ser nula");
        }
        this.unidadeMedida = unidadeMedida;
        this.quantidadeEstoque = BigDecimal.ZERO;
        this.quantidadeMinima = BigDecimal.ZERO;
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
    }

    public Insumo(String nome, UnidadeMedida unidadeMedida, BigDecimal quantidadeEstoque, BigDecimal quantidadeMinima) {
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("RN2: A unidade de medida é obrigatória.");
        }
        validarSaldosNaoNegativos(quantidadeEstoque, quantidadeMinima);
        this.unidadeMedida = unidadeMedida;
        this.quantidadeEstoque = quantidadeEstoque != null ? quantidadeEstoque : BigDecimal.ZERO;
        this.quantidadeMinima = quantidadeMinima != null ? quantidadeMinima : BigDecimal.ZERO;
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
    }

    public void atualizarDados(String nome, UnidadeMedida unidadeMedida, BigDecimal quantidadeEstoque, BigDecimal quantidadeMinima) {
        this.nome = exigirTexto(nome, "nome");
        if (unidadeMedida == null) {
            throw new IllegalArgumentException("RN2: A unidade de medida é obrigatória.");
        }
        validarSaldosNaoNegativos(quantidadeEstoque, quantidadeMinima);
        this.unidadeMedida = unidadeMedida;
        this.quantidadeEstoque = quantidadeEstoque != null ? quantidadeEstoque : BigDecimal.ZERO;
        this.quantidadeMinima = quantidadeMinima != null ? quantidadeMinima : BigDecimal.ZERO;
    }

    // F15.3 / RN3: Inativar sem perder histórico
    public void inativar() {
        this.ativo = false;
    }

    public void ativar() {
        this.ativo = true;
    }

    private void validarSaldosNaoNegativos(BigDecimal estoque, BigDecimal minimo) {
        if (estoque != null && estoque.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: O saldo em estoque de um insumo não pode ser negativo.");
        }
        if (minimo != null && minimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: A quantidade mínima de um insumo não pode ser negativa.");
        }
    }

    public String getCodigo() { return codigo; }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public UnidadeMedida getUnidadeMedida() { return unidadeMedida; }
    public BigDecimal getQuantidadeEstoque() { return quantidadeEstoque; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public BigDecimal getQuantidadeMinima() { return quantidadeMinima; }
    public Boolean getAtivo() { return ativo; }

    public void setNome(String nome) { this.nome = nome; }
    public void setUnidadeMedida(UnidadeMedida unidadeMedida) { this.unidadeMedida = unidadeMedida; }
    public void setQuantidadeEstoque(BigDecimal quantidadeEstoque) {
        if (quantidadeEstoque != null && quantidadeEstoque.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: O saldo em estoque não pode ser negativo.");
        }
        this.quantidadeEstoque = quantidadeEstoque;
    }
    public void setQuantidadeMinima(BigDecimal quantidadeMinima) {
        if (quantidadeMinima != null && quantidadeMinima.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: A quantidade mínima não pode ser negativa.");
        }
        this.quantidadeMinima = quantidadeMinima;
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }
}