package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "faixas_cep_assinatura")
public class FaixaCepAssinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cep_inicial", nullable = false, length = 8)
    private String cepInicial;

    @Column(name = "cep_final", nullable = false, length = 8)
    private String cepFinal;

    @Column(nullable = false, length = 120)
    private String regiao;

    protected FaixaCepAssinatura() {
    }

    public FaixaCepAssinatura(String cepInicial, String cepFinal, String regiao) {
        this.cepInicial = normalizarCep(cepInicial);
        this.cepFinal = normalizarCep(cepFinal);
        if (this.cepInicial.compareTo(this.cepFinal) > 0) {
            throw new IllegalArgumentException("cepInicial deve ser menor ou igual a cepFinal");
        }
        this.regiao = PlanoAssinatura.exigirTexto(regiao, "regiao");
    }

    public boolean contem(String cep) {
        String normalizado = normalizarCep(cep);
        return cepInicial.compareTo(normalizado) <= 0 && cepFinal.compareTo(normalizado) >= 0;
    }

    private static String normalizarCep(String cep) {
        if (cep == null) {
            throw new IllegalArgumentException("cep nao pode ser nulo");
        }
        String normalizado = cep.replace("-", "").replace(" ", "");
        if (!normalizado.matches("\\d{8}")) {
            throw new IllegalArgumentException("cep deve conter 8 digitos");
        }
        return normalizado;
    }

    public Long getId() {
        return id;
    }

    public String getCepInicial() {
        return cepInicial;
    }

    public String getCepFinal() {
        return cepFinal;
    }

    public String getRegiao() {
        return regiao;
    }
}
