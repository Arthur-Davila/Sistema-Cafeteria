package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.model.PagamentoId;
import com.cafeteria.pagamento.domain.model.StatusDaTransacao;
import com.cafeteria.pagamento.domain.model.StatusDoPagamento;
import com.cafeteria.pagamento.domain.model.Transacao;
import com.cafeteria.pagamento.domain.model.TransacaoId;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Modelo de persistência do agregado Pagamento (o domínio fica livre de anotações JPA). */
@Entity
@Table(name = "pagamento")
public class PagamentoJpa {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID pedidoId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDoPagamento status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pagamento_transacao", joinColumns = @JoinColumn(name = "pagamento_id"))
    @OrderColumn(name = "ordem")
    private List<TransacaoJpa> transacoes = new ArrayList<>();

    protected PagamentoJpa() {
    }

    @Embeddable
    public static class TransacaoJpa {
        private UUID id;
        @Enumerated(EnumType.STRING)
        private FormaDePagamento forma;
        @Column(precision = 12, scale = 2)
        private BigDecimal valor;
        @Enumerated(EnumType.STRING)
        private StatusDaTransacao status;
        private String chaveDeIdempotencia;
        private String referenciaExterna;
        private UUID clienteId;
        private Instant criadaEm;

        protected TransacaoJpa() {
        }
    }

    public static PagamentoJpa de(Pagamento pagamento) {
        PagamentoJpa jpa = new PagamentoJpa();
        jpa.id = pagamento.id().valor();
        jpa.pedidoId = pagamento.pedidoId().valor();
        jpa.valorTotal = pagamento.valorTotal().valor();
        jpa.status = pagamento.status();
        for (Transacao t : pagamento.transacoes()) {
            TransacaoJpa x = new TransacaoJpa();
            x.id = t.id().valor();
            x.forma = t.forma();
            x.valor = t.valor().valor();
            x.status = t.status();
            x.chaveDeIdempotencia = t.chaveDeIdempotencia();
            x.referenciaExterna = t.referenciaExterna();
            x.clienteId = t.clienteId() == null ? null : t.clienteId().valor();
            x.criadaEm = t.criadaEm();
            jpa.transacoes.add(x);
        }
        return jpa;
    }

    public Pagamento paraDominio() {
        List<Transacao> dominio = transacoes.stream()
                .map(x -> Transacao.reconstituir(new TransacaoId(x.id), x.forma, new Dinheiro(x.valor), x.status,
                        x.chaveDeIdempotencia, x.referenciaExterna,
                        x.clienteId == null ? null : new ClienteId(x.clienteId), x.criadaEm))
                .toList();
        return Pagamento.reconstituir(new PagamentoId(id), new PedidoId(pedidoId), new Dinheiro(valorTotal), status,
                dominio);
    }
}
