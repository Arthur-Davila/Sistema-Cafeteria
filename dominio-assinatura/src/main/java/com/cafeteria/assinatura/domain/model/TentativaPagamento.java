package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tentativas_pagamento_assinatura")
public class TentativaPagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assinatura_id", nullable = false)
    private Long assinaturaId;

    @Column(name = "data_faturamento", nullable = false)
    private LocalDate dataFaturamento;

    @Column(name = "data_tentativa", nullable = false)
    private LocalDate dataTentativa;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private boolean aprovada;

    protected TentativaPagamento() {
    }

    public TentativaPagamento(
            Long assinaturaId,
            LocalDate dataFaturamento,
            LocalDate dataTentativa,
            BigDecimal valor,
            boolean aprovada) {
        this.assinaturaId = assinaturaId;
        this.dataFaturamento = dataFaturamento;
        this.dataTentativa = dataTentativa;
        this.valor = valor;
        this.aprovada = aprovada;
    }

    public Long getId() {
        return id;
    }

    public Long getAssinaturaId() {
        return assinaturaId;
    }

    public LocalDate getDataFaturamento() {
        return dataFaturamento;
    }

    public LocalDate getDataTentativa() {
        return dataTentativa;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public boolean isAprovada() {
        return aprovada;
    }
}
