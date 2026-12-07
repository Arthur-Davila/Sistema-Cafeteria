package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.model.TipoEstacao;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "estacao_producao")
public class EstacaoJpa {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEstacao tipo;

    private boolean ativa;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "estacao_fila", joinColumns = @JoinColumn(name = "estacao_id"))
    @OrderColumn(name = "ordem")
    private List<EntradaJpa> fila = new ArrayList<>();

    protected EstacaoJpa() {
    }

    @Embeddable
    public static class EntradaJpa {
        private UUID pedidoId;
        private int minutos;
        private Instant entrouEm;

        protected EntradaJpa() {
        }
    }

    public static EstacaoJpa de(EstacaoDeProducao estacao) {
        EstacaoJpa jpa = new EstacaoJpa();
        jpa.id = estacao.id().valor();
        jpa.nome = estacao.nome();
        jpa.tipo = estacao.tipo();
        jpa.ativa = estacao.ativa();
        for (EstacaoDeProducao.EntradaNaFila entrada : estacao.fila()) {
            EntradaJpa e = new EntradaJpa();
            e.pedidoId = entrada.pedidoId().valor();
            e.minutos = entrada.minutos();
            e.entrouEm = entrada.entrouEm();
            jpa.fila.add(e);
        }
        return jpa;
    }

    public EstacaoDeProducao paraDominio() {
        List<EstacaoDeProducao.EntradaNaFila> entradas = fila.stream()
                .map(e -> new EstacaoDeProducao.EntradaNaFila(new PedidoId(e.pedidoId), e.minutos, e.entrouEm))
                .toList();
        return EstacaoDeProducao.reconstituir(new EstacaoId(id), nome, tipo, ativa, entradas);
    }
}
