package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "desconto_em_folha")
public class DescontoEmFolhaJpa {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID caixaId;

    @Column(nullable = false)
    private UUID operadorId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(nullable = false)
    private UUID decididoPor;

    @Column(nullable = false)
    private Instant criadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDoDesconto status;

    private Instant atualizadoEm;

    @Column(length = 500)
    private String motivoDoCancelamento;

    protected DescontoEmFolhaJpa() {
    }

    public static DescontoEmFolhaJpa de(DescontoEmFolha d) {
        DescontoEmFolhaJpa jpa = new DescontoEmFolhaJpa();
        jpa.id = d.id().valor();
        jpa.caixaId = d.caixaId().valor();
        jpa.operadorId = d.operadorId().valor();
        jpa.valor = d.valor().valor();
        jpa.motivo = d.motivo();
        jpa.decididoPor = d.decididoPor().valor();
        jpa.criadoEm = d.criadoEm();
        jpa.status = d.status();
        jpa.atualizadoEm = d.atualizadoEm();
        jpa.motivoDoCancelamento = d.motivoDoCancelamento();
        return jpa;
    }

    public DescontoEmFolha paraDominio() {
        return DescontoEmFolha.reconstituir(new DescontoId(id), new CaixaId(caixaId), new FuncionarioId(operadorId),
                new Dinheiro(valor), motivo, new FuncionarioId(decididoPor), criadoEm, status, atualizadoEm,
                motivoDoCancelamento);
    }
}
