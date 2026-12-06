package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

@Embeddable
public class PeriodoSuspensao {
    @Column(name = "inicio_suspensao", nullable = false)
    private LocalDate inicio;

    @Column(name = "fim_suspensao")
    private LocalDate fim;

    protected PeriodoSuspensao() {
    }

    public PeriodoSuspensao(LocalDate inicio) {
        this.inicio = inicio;
    }

    public void regularizar(LocalDate data) {
        fim = data;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }
}
