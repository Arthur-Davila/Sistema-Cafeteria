package com.cafeteria.aplicacao.assinatura.port;

import com.cafeteria.assinatura.domain.model.NotificacaoAssinatura;

import java.time.Instant;
import java.util.List;

public interface NotificacaoAssinaturaPort {
    void enfileirar(Long assinaturaId, String clienteId, String mensagem, Instant criadaEm);

    List<NotificacaoAssinatura> listarPendentes();

    void marcarEnviada(Long notificacaoId);
}
