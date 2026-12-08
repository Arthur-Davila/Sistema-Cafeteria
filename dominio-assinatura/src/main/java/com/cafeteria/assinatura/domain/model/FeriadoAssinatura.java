package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "feriados_assinatura", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"data_feriado", "municipio"})
})
public class FeriadoAssinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_feriado", nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 160)
    private String descricao;

    @Column(nullable = false)
    private boolean nacional;

    @Column(nullable = false, length = 120)
    private String municipio = "";

    protected FeriadoAssinatura() {
    }

    public FeriadoAssinatura(LocalDate data, String descricao, boolean nacional, String municipio) {
        if (data == null) {
            throw new IllegalArgumentException("data nao pode ser nula");
        }
        this.data = data;
        this.descricao = PlanoAssinatura.exigirTexto(descricao, "descricao");
        this.nacional = nacional;
        if (nacional) {
            this.municipio = "";
        } else {
            this.municipio = PlanoAssinatura.exigirTexto(municipio, "municipio");
        }
    }

    public Long getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isNacional() {
        return nacional;
    }

    public String getMunicipio() {
        return municipio;
    }
}
