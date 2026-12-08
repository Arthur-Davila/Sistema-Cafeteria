package com.cafeteria.backend.assinatura;

import com.cafeteria.aplicacao.assinatura.port.GatewayPagamentoPort;
import com.cafeteria.aplicacao.pagamento.PortaDoGatewayDeCartao;
import com.cafeteria.compartilhado.domain.Dinheiro;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class GatewayPagamentoAssinaturaAdapter implements GatewayPagamentoPort {

    private final PortaDoGatewayDeCartao gateway;

    public GatewayPagamentoAssinaturaAdapter(PortaDoGatewayDeCartao gateway) {
        this.gateway = Objects.requireNonNull(gateway, "gateway");
    }

    @Override
    public Resultado cobrar(String clienteId, String referencia, BigDecimal valor) {
        Objects.requireNonNull(clienteId, "clienteId");
        Objects.requireNonNull(referencia, "referencia");
        Objects.requireNonNull(valor, "valor");

        Dinheiro dinheiro = new Dinheiro(valor);

        PortaDoGatewayDeCartao.Resposta resposta = Objects.requireNonNull(
                gateway.autorizar(dinheiro, referencia),
                "gateway de cartão retornou resposta nula"
        );

        return resposta.aprovada()
                ? Resultado.APROVADO
                : Resultado.RECUSADO;
    }
}