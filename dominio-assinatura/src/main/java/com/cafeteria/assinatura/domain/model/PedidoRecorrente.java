package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pedidos_assinatura")
public class PedidoRecorrente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assinatura_id", nullable = false)
    private Long assinaturaId;

    @Column(name = "cliente_id", nullable = false, length = 120)
    private String clienteId;

    @Column(name = "data_faturamento", nullable = false)
    private LocalDate dataFaturamento;

    @Column(name = "data_geracao", nullable = false)
    private LocalDate dataGeracao;

    @Column(name = "grao_original_id", nullable = false)
    private Long graoOriginalId;

    @Column(name = "grao_entregue_id", nullable = false)
    private Long graoEntregueId;

    @Column(name = "desconto_progressivo_percentual", nullable = false)
    private int descontoProgressivoPercentual;

    @Column(name = "desconto_substituicao_percentual", nullable = false, precision = 5, scale = 2)
    private BigDecimal descontoSubstituicaoPercentual;

    @Column(name = "valor_plano", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPlano;

    @Column(name = "valor_frete", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorFrete;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "grao_substituido", nullable = false)
    private boolean graoSubstituido;

    protected PedidoRecorrente() {
    }

    public PedidoRecorrente(
            Long assinaturaId,
            String clienteId,
            LocalDate dataFaturamento,
            LocalDate dataGeracao,
            Long graoOriginalId,
            Long graoEntregueId,
            int descontoProgressivoPercentual,
            boolean substituicao,
            BigDecimal valorPlano,
            BigDecimal valorFrete,
            BigDecimal valorTotal) {
        this.assinaturaId = assinaturaId;
        this.clienteId = clienteId;
        this.dataFaturamento = dataFaturamento;
        this.dataGeracao = dataGeracao;
        this.graoOriginalId = graoOriginalId;
        this.graoEntregueId = graoEntregueId;
        this.descontoProgressivoPercentual = descontoProgressivoPercentual;
        this.descontoSubstituicaoPercentual = substituicao ? new BigDecimal("10.00") : BigDecimal.ZERO;
        this.valorPlano = valorPlano;
        this.valorFrete = valorFrete;
        this.valorTotal = valorTotal;
        this.graoSubstituido = !graoOriginalId.equals(graoEntregueId);
    }

    public Long getId() {
        return id;
    }

    public Long getAssinaturaId() {
        return assinaturaId;
    }

    public String getClienteId() {
        return clienteId;
    }

    public LocalDate getDataFaturamento() {
        return dataFaturamento;
    }

    public LocalDate getDataGeracao() {
        return dataGeracao;
    }

    public Long getGraoOriginalId() {
        return graoOriginalId;
    }

    public Long getGraoEntregueId() {
        return graoEntregueId;
    }

    public int getDescontoProgressivoPercentual() {
        return descontoProgressivoPercentual;
    }

    public BigDecimal getDescontoSubstituicaoPercentual() {
        return descontoSubstituicaoPercentual;
    }

    public BigDecimal getValorPlano() {
        return valorPlano;
    }

    public BigDecimal getValorFrete() {
        return valorFrete;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public boolean isGraoSubstituido() {
        return graoSubstituido;
    }
}
