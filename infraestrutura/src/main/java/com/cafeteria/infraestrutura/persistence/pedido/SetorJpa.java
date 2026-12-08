package com.cafeteria.infraestrutura.persistence.pedido;

import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "setor_producao")
public class SetorJpa {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String nome;

    private boolean ativo;

    protected SetorJpa() {
    }

    public static SetorJpa de(SetorDeProducao setor) {
        SetorJpa jpa = new SetorJpa();
        jpa.id = setor.id().valor();
        jpa.nome = setor.nome();
        jpa.ativo = setor.ativo();
        return jpa;
    }

    public SetorDeProducao paraDominio() {
        return SetorDeProducao.reconstituir(new SetorId(id), nome, ativo);
    }
}
