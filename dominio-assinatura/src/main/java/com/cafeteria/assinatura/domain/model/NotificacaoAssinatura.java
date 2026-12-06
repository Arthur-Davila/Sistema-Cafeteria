package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "notificacoes_assinatura")
public class NotificacaoAssinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assinatura_id", nullable = false)
    private Long assinaturaId;

    @Column(name = "cliente_id", nullable = false, length = 120)
    private String clienteId;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    @Column(nullable = false, length = 20)
    private String status = "PENDENTE";

    protected NotificacaoAssinatura() {
    }

    public NotificacaoAssinatura(Long assinaturaId, String clienteId, String mensagem, Instant criadaEm) {
        this.assinaturaId = assinaturaId;
        this.clienteId = clienteId;
        this.mensagem = mensagem;
        this.criadaEm = criadaEm;
    }

    public Long getId() {
        return id;
    }

    public Long getAssinaturaId() {
        return assinaturaId;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getMensagem() {
        return mensagem;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public String getStatus() {
        return status;
    }

    public void marcarEnviada() {
        if (!"PENDENTE".equals(status)) {
            throw new IllegalStateException("A notificacao nao esta pendente");
        }
        status = "ENVIADA";
    }
}
