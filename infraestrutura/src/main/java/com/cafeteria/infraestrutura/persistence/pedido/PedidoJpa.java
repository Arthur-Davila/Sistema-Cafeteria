package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.RegistroDeStatus;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.pedido.domain.model.SetorId;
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

/**
 * MODELO DE PERSISTÊNCIA do agregado Pedido. Fica separado do modelo de domínio de propósito:
 * as anotações JPA ficam só aqui (arquitetura limpa) e o domínio continua puro.
 * A conversão é feita por {@link #de(Pedido)} e {@link #paraDominio()}.
 */
@Entity
@Table(name = "pedido")
public class PedidoJpa {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Canal canal;

    private UUID clienteId;

    @Column(nullable = false)
    private Instant criadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    private boolean emFilaDeEspera;
    private int minutosEstimados;
    private boolean cancelamentoPendente;
    @Column(precision = 12, scale = 2)
    private BigDecimal descontoPromocional = BigDecimal.ZERO;

    // @OrderColumn evita o erro "cannot simultaneously fetch multiple bags" com duas coleções EAGER
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pedido_item", joinColumns = @JoinColumn(name = "pedido_id"))
    @OrderColumn(name = "ordem")
    private List<ItemJpa> itens = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pedido_historico", joinColumns = @JoinColumn(name = "pedido_id"))
    @OrderColumn(name = "ordem")
    private List<RegistroJpa> historico = new ArrayList<>();

    protected PedidoJpa() {
    }

    @Embeddable
    public static class ItemJpa {
        private UUID produtoId;
        private String nomeProduto;
        @Column(precision = 12, scale = 2)
        private BigDecimal precoUnitario;
        private int quantidade;
        private int minutosDePreparo;
        @Column(name = "setor_id")
        private UUID setorId;

        protected ItemJpa() {
        }
    }

    @Embeddable
    public static class RegistroJpa {
        @Enumerated(EnumType.STRING)
        private StatusPedido status;
        private Instant registradoEm;
        private String observacao;

        protected RegistroJpa() {
        }
    }

    public static PedidoJpa de(Pedido pedido) {
        PedidoJpa jpa = new PedidoJpa();
        jpa.id = pedido.id().valor();
        jpa.canal = pedido.canal();
        jpa.clienteId = pedido.clienteId() == null ? null : pedido.clienteId().valor();
        jpa.criadoEm = pedido.criadoEm();
        jpa.status = pedido.status();
        jpa.emFilaDeEspera = pedido.emFilaDeEspera();
        jpa.minutosEstimados = pedido.minutosEstimados();
        jpa.cancelamentoPendente = pedido.cancelamentoPendenteDeAprovacao();
        jpa.descontoPromocional = pedido.descontoPromocional().valor();
        for (ItemPedido item : pedido.itens()) {
            ItemJpa i = new ItemJpa();
            i.produtoId = item.produtoId().valor();
            i.nomeProduto = item.nomeProduto();
            i.precoUnitario = item.precoUnitario().valor();
            i.quantidade = item.quantidade();
            i.minutosDePreparo = item.minutosDePreparo();
            i.setorId = item.setor().valor();
            jpa.itens.add(i);
        }
        for (RegistroDeStatus registro : pedido.historico()) {
            RegistroJpa r = new RegistroJpa();
            r.status = registro.status();
            r.registradoEm = registro.em();
            r.observacao = registro.observacao();
            jpa.historico.add(r);
        }
        return jpa;
    }

    public Pedido paraDominio() {
        List<ItemPedido> itensDominio = itens.stream()
                .map(i -> new ItemPedido(new ProdutoId(i.produtoId), i.nomeProduto, new Dinheiro(i.precoUnitario),
                        i.quantidade, i.minutosDePreparo, new SetorId(i.setorId)))
                .toList();
        List<RegistroDeStatus> historicoDominio = historico.stream()
                .map(r -> new RegistroDeStatus(r.status, r.registradoEm, r.observacao))
                .toList();
        return Pedido.reconstituir(new PedidoId(id), canal, clienteId == null ? null : new ClienteId(clienteId),
                criadoEm, status, itensDominio, historicoDominio,
                new Dinheiro(descontoPromocional == null ? BigDecimal.ZERO : descontoPromocional),
                emFilaDeEspera, minutosEstimados,
                cancelamentoPendente);
    }

    public UUID getId() {
        return id;
    }
}
