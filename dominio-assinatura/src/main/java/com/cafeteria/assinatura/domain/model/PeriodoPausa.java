package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

@Embeddable
public class PeriodoPausa {
    @Column(name = "inicio_pausa", nullable = false)
    private LocalDate inicio;

    @Column(name = "retomada_prevista", nullable = false)
    private LocalDate retomadaPrevista;

    @Column(name = "retomada_real")
    private LocalDate retomadaReal;

    protected PeriodoPausa() {
    }

    public PeriodoPausa(LocalDate inicio, LocalDate retomadaPrevista) {
        this.inicio = inicio;
        this.retomadaPrevista = retomadaPrevista;
    }

    public void retomar(LocalDate data) {
        retomadaReal = data;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getRetomadaPrevista() {
        return retomadaPrevista;
    }

    public LocalDate getRetomadaReal() {
        return retomadaReal;
    }
}
