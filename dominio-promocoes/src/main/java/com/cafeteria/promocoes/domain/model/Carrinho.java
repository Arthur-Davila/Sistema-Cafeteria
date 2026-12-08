package com.cafeteria.promocoes.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carrinhos")
public class Carrinho {
    @Id
    private String id;
    private String clienteCpf;
    private Long cupomId;

    @OneToMany(mappedBy = "carrinho", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemCarrinho> itens = new ArrayList<>();

    protected Carrinho() {
    }

    public Carrinho(String id, String clienteCpf) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id nao pode ser vazio");
        this.id = id;
        this.clienteCpf = clienteCpf == null ? null : clienteCpf.replaceAll("\\D", "");
    }

    public void adicionar(ItemCarrinho item) {
        item.vincular(this);
        itens.add(item);
    }
    public void limpar() {
        itens.clear();
    }
    public void aplicarCupom(Long cupomId) { this.cupomId = cupomId; }
    public void removerCupom() { this.cupomId = null; }
    public void atualizarClienteCpf(String cpf) {
        this.clienteCpf = cpf == null ? null : cpf.replaceAll("\\D", "");
    }
    public String getId() { return id; }
    public String getClienteCpf() { return clienteCpf; }
    public Long getCupomId() { return cupomId; }
    public List<ItemCarrinho> getItens() { return List.copyOf(itens); }
}
