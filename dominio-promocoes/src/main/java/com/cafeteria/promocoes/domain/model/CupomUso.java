package com.cafeteria.promocoes.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "cupons_usos", uniqueConstraints = @UniqueConstraint(columnNames = {"cupom_id", "cpf"}))
public class CupomUso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long cupomId;
    private String cpf;
    private String carrinhoId;
    private LocalDateTime usadoEm;

    protected CupomUso() {
    }

    public CupomUso(Long cupomId, String cpf, String carrinhoId) {
        if (cupomId == null) throw new IllegalArgumentException("cupomId nao pode ser nulo");
        if (cpf == null || cpf.isBlank()) throw new IllegalArgumentException("cpf nao pode ser vazio");
        this.cupomId = cupomId;
        this.cpf = cpf.replaceAll("\\D", "");
        this.carrinhoId = carrinhoId;
        this.usadoEm = LocalDateTime.now();
    }

    public Long getCupomId() { return cupomId; }
    public String getCpf() { return cpf; }
}
