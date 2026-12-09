package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "graos_assinatura")
public class GraoAssinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TorraCafe torra;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "grao_assinatura_notas", joinColumns = @JoinColumn(name = "grao_id"))
    @Column(name = "nota", nullable = false, length = 80)
    @OrderColumn(name = "ordem")
    private List<String> notasSensoriais = new ArrayList<>();

    @Column(nullable = false)
    private int estoqueUnidades;

    @Column(nullable = false)
    private boolean ativo = true;

    protected GraoAssinatura() {
    }

    public GraoAssinatura(String nome, TorraCafe torra, Set<String> notasSensoriais, int estoqueUnidades) {
        atualizar(nome, torra, notasSensoriais, estoqueUnidades);
    }

    public void atualizar(String nome, TorraCafe torra, Set<String> notas, int estoqueUnidades) {
        this.nome = PlanoAssinatura.exigirTexto(nome, "nome");
        this.torra = PlanoAssinatura.exigirNaoNulo(torra, "torra");
        if (notas == null) {
            throw new IllegalArgumentException("notasSensoriais nao pode ser nulo");
        }
        if (estoqueUnidades < 0) {
            throw new IllegalArgumentException("estoqueUnidades nao pode ser negativo");
        }
        LinkedHashSet<String> notasNormalizadas = new LinkedHashSet<>();
        for (String nota : notas) {
            notasNormalizadas.add(PlanoAssinatura.exigirTexto(nota, "nota").toLowerCase(java.util.Locale.ROOT));
        }
        this.notasSensoriais.clear();
        this.notasSensoriais.addAll(notasNormalizadas);
        this.estoqueUnidades = estoqueUnidades;
        this.ativo = true;
    }

    public void atualizarEstoque(int estoqueUnidades) {
        if (estoqueUnidades < 0) {
            throw new IllegalArgumentException("estoqueUnidades nao pode ser negativo");
        }
        this.estoqueUnidades = estoqueUnidades;
    }

    public void consumirUnidade() {
        if (estoqueUnidades <= 0) {
            throw new IllegalStateException("O grao nao possui estoque disponivel");
        }
        estoqueUnidades--;
    }

    public void desativar() {
        ativo = false;
    }

    public void reativar() {
        ativo = true;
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

    public TorraCafe getTorra() {
        return torra;
    }

    public Set<String> getNotasSensoriais() {
        return Set.copyOf(notasSensoriais);
    }

    public int getEstoqueUnidades() {
        return estoqueUnidades;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
