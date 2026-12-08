package com.cafeteria.aplicacao.bdd.suporte;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Relogio que o cenario pode ajustar ("Dado que hoje e ..."). */
public class RelogioAjustavel extends Clock {

    private Instant agora = Instant.parse("2026-12-07T12:00:00Z");

    public void definirHoje(LocalDate hoje) {
        agora = hoje.atTime(12, 0).toInstant(ZoneOffset.UTC);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return agora;
    }
}
