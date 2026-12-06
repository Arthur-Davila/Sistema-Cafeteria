package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "planos_assinatura")
public class PlanoAssinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PeriodicidadeAssinatura periodicidade;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorBase;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorFrete;

    @Column(nullable = false)
    private boolean ativo;

    protected PlanoAssinatura() {
    }

    public PlanoAssinatura(
            String nome,
            PeriodicidadeAssinatura periodicidade,
            BigDecimal valorBase,
            BigDecimal valorFrete) {
        atualizar(nome, periodicidade, valorBase, valorFrete);
        ativo = true;
    }

    public void atualizar(
            String nome,
            PeriodicidadeAssinatura periodicidade,
            BigDecimal valorBase,
            BigDecimal valorFrete) {
        this.nome = exigirTexto(nome, "nome");
        this.periodicidade = exigirNaoNulo(periodicidade, "periodicidade");
        this.valorBase = exigirValor(valorBase, "valorBase", false);
        this.valorFrete = exigirValor(valorFrete, "valorFrete", true);
    }

    public void desativar() {
        ativo = false;
    }

    public void ativar() {
        ativo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public PeriodicidadeAssinatura getPeriodicidade() {
        return periodicidade;
    }

    public BigDecimal getValorBase() {
        return valorBase;
    }

    public BigDecimal getValorFrete() {
        return valorFrete;
    }

    public boolean isAtivo() {
        return ativo;
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    static <T> T exigirNaoNulo(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " nao pode ser nulo");
        }
        return valor;
    }

    private static BigDecimal exigirValor(BigDecimal valor, String campo, boolean aceitaZero) {
        if (valor == null || (aceitaZero ? valor.signum() < 0 : valor.signum() <= 0)) {
            throw new IllegalArgumentException(campo + (aceitaZero
                    ? " nao pode ser negativo"
                    : " deve ser maior que zero"));
        }
        return valor.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
