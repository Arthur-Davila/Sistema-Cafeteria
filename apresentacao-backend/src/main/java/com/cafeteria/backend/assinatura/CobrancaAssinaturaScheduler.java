package com.cafeteria.backend.assinatura;

import com.cafeteria.aplicacao.assinatura.port.GatewayPagamentoPort;
import com.cafeteria.aplicacao.assinatura.service.AssinaturaService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@ConditionalOnProperty(name = "cafeteria.assinatura.cobrancas.automaticas", havingValue = "true")
public class CobrancaAssinaturaScheduler {
    private final AssinaturaService service;

    public CobrancaAssinaturaScheduler(
            AssinaturaService service, GatewayPagamentoPort gatewayPagamento) {
        this.service = Objects.requireNonNull(service, "service");
        Objects.requireNonNull(gatewayPagamento, "gatewayPagamento");
    }

    @Scheduled(cron = "${cafeteria.assinatura.cobrancas.cron:0 0 2 * * *}")
    public void processarCobrancas() {
        service.processarCobrancas();
    }
}
