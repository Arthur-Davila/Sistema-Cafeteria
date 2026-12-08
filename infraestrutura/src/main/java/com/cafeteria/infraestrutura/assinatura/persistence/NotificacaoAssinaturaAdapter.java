package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.exception.RecursoAssinaturaNaoEncontradoException;
import com.cafeteria.aplicacao.assinatura.port.NotificacaoAssinaturaPort;
import com.cafeteria.assinatura.domain.model.NotificacaoAssinatura;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class NotificacaoAssinaturaAdapter implements NotificacaoAssinaturaPort {
    private final SpringDataNotificacaoAssinaturaRepository repository;

    public NotificacaoAssinaturaAdapter(SpringDataNotificacaoAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void enfileirar(Long assinaturaId, String clienteId, String mensagem, Instant criadaEm) {
        repository.save(new NotificacaoAssinatura(assinaturaId, clienteId, mensagem, criadaEm));
    }

    @Override
    public List<NotificacaoAssinatura> listarPendentes() {
        return repository.findAllByStatusOrderByCriadaEmAsc("PENDENTE");
    }

    @Override
    public void marcarEnviada(Long notificacaoId) {
        NotificacaoAssinatura notificacao = repository.findById(notificacaoId)
                .orElseThrow(() -> new RecursoAssinaturaNaoEncontradoException("Notificacao"));
        notificacao.marcarEnviada();
        repository.save(notificacao);
    }
}
