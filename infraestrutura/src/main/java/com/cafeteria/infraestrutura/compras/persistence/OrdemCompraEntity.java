package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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

@Entity
@Table(name = "ordens_compra")
public class OrdemCompraEntity {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "fornecedor_id", nullable = false, length = 36)
    private String fornecedorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "origem", nullable = false, length = 20)
    private OrigemOrdemCompra origem;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusOrdemCompra status;

    @Column(name = "criada_por", nullable = false, length = 20)
    private String criadaPor;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    @Column(name = "emitida_em")
    private Instant emitidaEm;

    @Column(name = "recebida_em")
    private Instant recebidaEm;

    @Column(name = "recebida_por", length = 20)
    private String recebidaPor;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ordem_compra_itens", joinColumns = @JoinColumn(name = "ordem_id"))
    @OrderColumn(name = "posicao")
    private List<ItemOrdemCompraEmbeddable> itens = new ArrayList<>();

    protected OrdemCompraEntity() {
    }

    static OrdemCompraEntity de(OrdemCompra ordem) {
        OrdemCompraEntity entidade = new OrdemCompraEntity();
        entidade.id = ordem.getId();
        entidade.fornecedorId = ordem.getFornecedorId();
        entidade.origem = ordem.getOrigem();
        entidade.criadaPor = ordem.getCriadaPor();
        entidade.criadaEm = ordem.getCriadaEm();
        entidade.atualizar(ordem);
        return entidade;
    }

    void atualizar(OrdemCompra ordem) {
        this.status = ordem.getStatus();
        this.emitidaEm = ordem.getEmitidaEm();
        this.recebidaEm = ordem.getRecebidaEm();
        this.recebidaPor = ordem.getRecebidaPor();
        this.itens.clear();
        ordem.getItens().forEach(item -> this.itens.add(ItemOrdemCompraEmbeddable.de(item)));
    }

    OrdemCompra paraDominio() {
        return OrdemCompra.restaurar(id, fornecedorId, origem,
                itens.stream().map(ItemOrdemCompraEmbeddable::paraDominio).toList(),
                status, criadaPor, criadaEm, emitidaEm, recebidaEm, recebidaPor);
    }
}
