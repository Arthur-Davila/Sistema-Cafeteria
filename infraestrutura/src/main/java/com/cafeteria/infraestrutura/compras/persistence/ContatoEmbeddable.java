package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.compras.domain.model.Contato;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ContatoEmbeddable {

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "telefone", length = 30)
    private String telefone;

    protected ContatoEmbeddable() {
    }

    static ContatoEmbeddable de(Contato contato) {
        ContatoEmbeddable embeddable = new ContatoEmbeddable();
        embeddable.nome = contato.nome();
        embeddable.email = contato.email();
        embeddable.telefone = contato.telefone();
        return embeddable;
    }

    Contato paraDominio() {
        return new Contato(nome, email, telefone);
    }
}
