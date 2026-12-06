package com.cafeteria.promocoes.domain.model;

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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "campanhas_promocionais")
public class Campanha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPromocao tipo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModalidadeDesconto modalidade;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPromocao status;

    @Column(precision = 12, scale = 2)
    private BigDecimal percentual;
    @Column(precision = 12, scale = 2)
    private BigDecimal valorDesconto;
    private LocalDate inicio;
    private LocalDate fim;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private Long produtoGatilhoId;
    private Long produtoAlvoId;
    private String categoriaGatilho;
    private String categoriaAlvo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "campanha_produtos_elegiveis", joinColumns = @JoinColumn(name = "campanha_id"))
    @Column(name = "produto_id")
    private Set<Long> produtosElegiveis = new HashSet<>();

    protected Campanha() {
    }

    public Campanha(String nome, TipoPromocao tipo, ModalidadeDesconto modalidade,
                    LocalDate inicio, LocalDate fim, BigDecimal percentual,
                    BigDecimal valorDesconto, Set<Long> produtosElegiveis,
                    Long produtoGatilhoId, Long produtoAlvoId,
                    String categoriaGatilho, String categoriaAlvo,
                    LocalTime horaInicio, LocalTime horaFim) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("nome nao pode ser vazio");
        if (tipo == null) throw new IllegalArgumentException("tipo nao pode ser nulo");
        if (modalidade == null) throw new IllegalArgumentException("modalidade nao pode ser nula");
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new IllegalArgumentException("fim nao pode ser anterior ao inicio");
        }
        this.nome = nome.trim();
        this.tipo = tipo;
        this.modalidade = modalidade;
        this.status = StatusPromocao.ATIVA;
        this.inicio = inicio;
        this.fim = fim;
        this.percentual = percentual;
        this.valorDesconto = valorDesconto;
        this.produtosElegiveis = produtosElegiveis == null ? new HashSet<>() : new HashSet<>(produtosElegiveis);
        this.produtoGatilhoId = produtoGatilhoId;
        this.produtoAlvoId = produtoAlvoId;
        this.categoriaGatilho = categoriaGatilho;
        this.categoriaAlvo = categoriaAlvo;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public void ativar() { status = StatusPromocao.ATIVA; }
    public void pausar() { status = StatusPromocao.PAUSADA; }
    public void encerrar() { status = StatusPromocao.ENCERRADA; }
    public boolean estaAtiva(LocalDate data) {
        return status == StatusPromocao.ATIVA
                && (inicio == null || !data.isBefore(inicio))
                && (fim == null || !data.isAfter(fim));
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoPromocao getTipo() { return tipo; }
    public ModalidadeDesconto getModalidade() { return modalidade; }
    public StatusPromocao getStatus() { return status; }
    public BigDecimal getPercentual() { return percentual; }
    public BigDecimal getValorDesconto() { return valorDesconto; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public Long getProdutoGatilhoId() { return produtoGatilhoId; }
    public Long getProdutoAlvoId() { return produtoAlvoId; }
    public String getCategoriaGatilho() { return categoriaGatilho; }
    public String getCategoriaAlvo() { return categoriaAlvo; }
    public Set<Long> getProdutosElegiveis() { return Set.copyOf(produtosElegiveis); }
}
