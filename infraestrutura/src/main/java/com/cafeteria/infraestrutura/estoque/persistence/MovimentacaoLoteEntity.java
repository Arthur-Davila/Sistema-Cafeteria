package com.cafeteria.infraestrutura.estoque.persistence;

import com.cafeteria.estoque.domain.model.MovimentacaoLote;
import com.cafeteria.estoque.domain.model.TipoMovimentacaoLote;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movimentacoes_lote")
public class MovimentacaoLoteEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private long sequencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_lote", nullable = false)
    private LoteEstoqueEntity lote;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMovimentacaoLote tipo;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    @Column(name = "responsavel_id", nullable = false, length = 120)
    private String responsavelId;

    @Column(name = "pedido_id", length = 120)
    private String pedidoId;

    @Column(name = "cliente_id", length = 120)
    private String clienteId;

    @Column(length = 500)
    private String observacao;

    protected MovimentacaoLoteEntity() {
    }

    void setLote(LoteEstoqueEntity lote) {
        this.lote = lote;
    }

    UUID getId() {
        return id;
    }

    void atualizar(MovimentacaoLote movimento) {
        id = movimento.id();
        sequencia = movimento.sequencia();
        tipo = movimento.tipo();
        quantidade = movimento.quantidade();
        ocorridoEm = movimento.ocorridoEm();
        responsavelId = movimento.responsavelId();
        pedidoId = movimento.pedidoId();
        clienteId = movimento.clienteId();
        observacao = movimento.observacao();
    }

    MovimentacaoLote paraDominio() {
        return new MovimentacaoLote(
                id, sequencia, tipo, quantidade, ocorridoEm, responsavelId,
                pedidoId, clienteId, observacao);
    }
}
