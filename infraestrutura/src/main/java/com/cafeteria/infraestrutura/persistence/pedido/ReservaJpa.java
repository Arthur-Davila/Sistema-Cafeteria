package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.model.ReservaId;
import com.cafeteria.pedido.domain.model.StatusDaReserva;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reserva_estoque")
public class ReservaJpa {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID pedidoId;

    @Column(nullable = false)
    private UUID produtoId;

    private int quantidade;
    private Instant criadaEm;
    private Instant expiraEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDaReserva status;

    protected ReservaJpa() {
    }

    public static ReservaJpa de(ReservaDeEstoque r) {
        ReservaJpa jpa = new ReservaJpa();
        jpa.id = r.id().valor();
        jpa.pedidoId = r.pedidoId().valor();
        jpa.produtoId = r.produtoId().valor();
        jpa.quantidade = r.quantidade();
        jpa.criadaEm = r.criadaEm();
        jpa.expiraEm = r.expiraEm();
        jpa.status = r.status();
        return jpa;
    }

    public ReservaDeEstoque paraDominio() {
        return ReservaDeEstoque.reconstituir(new ReservaId(id), new PedidoId(pedidoId), new ProdutoId(produtoId),
                quantidade, criadaEm, expiraEm, status);
    }
}
