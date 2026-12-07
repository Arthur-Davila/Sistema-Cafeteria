package com.cafeteria.backend.simulado;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.aplicacao.pagamento.PortaDoGatewayDeCartao;

/**
 * SIMULAÇÃO da adquirente de cartão. Regra de demonstração: aprova tudo até R$ 500,00 e recusa acima disso
 * (útil para mostrar o fluxo de recusa). Não há integração real, o que é aceitável para o trabalho.
 */
public class GatewayDeCartaoSimulado implements PortaDoGatewayDeCartao {

    private static final Dinheiro LIMITE = Dinheiro.reais(500);

    @Override
    public Resposta autorizar(Dinheiro valor, String chaveDeIdempotencia) {
        if (valor.ehMaiorQue(LIMITE)) {
            return new Resposta(false, null, "Limite do cartão excedido (simulação)");
        }
        return new Resposta(true, "SIM-" + chaveDeIdempotencia, null);
    }

    @Override
    public void estornar(String referencia) {
        // nada a fazer na simulação
    }
}
