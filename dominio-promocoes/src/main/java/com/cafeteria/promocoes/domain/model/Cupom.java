package com.cafeteria.promocoes.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cupons")
public class Cupom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String codigo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCupom tipo;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorMinimo;
    private LocalDate inicio;
    private LocalDate fim;
    private Integer limiteUsos;
    private int usos;
    @Column(nullable = false)
    private boolean ativo;

    protected Cupom() {
    }

    public Cupom(String codigo, TipoCupom tipo, BigDecimal valor, BigDecimal valorMinimo,
                 LocalDate inicio, LocalDate fim, Integer limiteUsos) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("codigo nao pode ser vazio");
        if (tipo == null) throw new IllegalArgumentException("tipo nao pode ser nulo");
        if (valor == null || valor.signum() <= 0) throw new IllegalArgumentException("valor deve ser maior que zero");
        if (valorMinimo == null || valorMinimo.signum() < 0) throw new IllegalArgumentException("valor minimo invalido");
        if (tipo == TipoCupom.PERCENTUAL && valor.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("cupom percentual nao pode exceder 100%");
        }
        if (fim != null && inicio != null && fim.isBefore(inicio)) {
            throw new IllegalArgumentException("fim nao pode ser anterior ao inicio");
        }
        if (limiteUsos != null && limiteUsos <= 0) throw new IllegalArgumentException("limite de usos invalido");
        this.codigo = codigo.trim().toUpperCase();
        this.tipo = tipo;
        this.valor = valor.setScale(2, java.math.RoundingMode.HALF_UP);
        this.valorMinimo = valorMinimo.setScale(2, java.math.RoundingMode.HALF_UP);
        this.inicio = inicio;
        this.fim = fim;
        this.limiteUsos = limiteUsos;
        this.ativo = true;
    }

    public void ativar() { ativo = true; }
    public void pausar() { ativo = false; }
    public void encerrar() { ativo = false; fim = LocalDate.now(); }
    public void registrarUso() {
        if (limiteUsos != null && usos >= limiteUsos) throw new IllegalStateException("limite global de usos atingido");
        usos++;
    }
    public boolean dentroDaValidade(LocalDate data) {
        return ativo
                && (inicio == null || !data.isBefore(inicio))
                && (fim == null || !data.isAfter(fim));
    }
    public boolean possuiLimiteDisponivel() { return limiteUsos == null || usos < limiteUsos; }
    public boolean atendeSubtotal(BigDecimal subtotal) { return subtotal.compareTo(valorMinimo) >= 0; }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public TipoCupom getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public BigDecimal getValorMinimo() { return valorMinimo; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
    public Integer getLimiteUsos() { return limiteUsos; }
    public int getUsos() { return usos; }
    public boolean isAtivo() { return ativo; }
}
