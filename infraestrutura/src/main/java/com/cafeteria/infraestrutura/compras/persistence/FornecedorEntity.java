package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.compras.domain.model.Cnpj;
import com.cafeteria.compras.domain.model.Fornecedor;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fornecedores")
public class FornecedorEntity {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "cnpj", nullable = false, unique = true, length = 14)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 200)
    private String razaoSocial;

    @Column(name = "prazo_entrega_dias", nullable = false)
    private int prazoEntregaDias;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "fornecedor_contatos", joinColumns = @JoinColumn(name = "fornecedor_id"))
    @OrderColumn(name = "posicao")
    private List<ContatoEmbeddable> contatos = new ArrayList<>();

    protected FornecedorEntity() {
    }

    static FornecedorEntity de(Fornecedor fornecedor) {
        FornecedorEntity entidade = new FornecedorEntity();
        entidade.id = fornecedor.getId();
        entidade.cnpj = fornecedor.getCnpj().numero();
        entidade.atualizar(fornecedor);
        return entidade;
    }

    void atualizar(Fornecedor fornecedor) {
        this.razaoSocial = fornecedor.getRazaoSocial();
        this.prazoEntregaDias = fornecedor.getPrazoEntregaDias();
        this.ativo = fornecedor.isAtivo();
        this.contatos.clear();
        fornecedor.getContatos().forEach(contato -> this.contatos.add(ContatoEmbeddable.de(contato)));
    }

    Fornecedor paraDominio() {
        return Fornecedor.restaurar(id, new Cnpj(cnpj), razaoSocial, prazoEntregaDias,
                contatos.stream().map(ContatoEmbeddable::paraDominio).toList(), ativo);
    }
}
