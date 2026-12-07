package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.Dinheiro;

/**
 * Padrão DECORATOR: repete a chamada ao gateway quando ele falha por erro técnico (timeout, rede). É seguro repetir
 * porque a MESMA chave de idempotência vai em todas as tentativas (F06 RN2): a adquirente não cobra duas vezes.
 * Recusa de negócio (cartão sem limite) NÃO é repetida.
 */
public class GatewayDeCartaoComNovaTentativa implements PortaDoGatewayDeCartao {

    private final PortaDoGatewayDeCartao interno;
    private final int tentativas;

    public GatewayDeCartaoComNovaTentativa(PortaDoGatewayDeCartao interno, int tentativas) {
        if (tentativas < 1) {
            throw new IllegalArgumentException("Informe ao menos 1 tentativa.");
        }
        this.interno = interno;
        this.tentativas = tentativas;
    }

    @Override
    public Resposta autorizar(Dinheiro valor, String chaveDeIdempotencia) {
        RuntimeException ultima = null;
        for (int i = 0; i < tentativas; i++) {
            try {
                return interno.autorizar(valor, chaveDeIdempotencia);
            } catch (RuntimeException e) {
                ultima = e;
            }
        }
        throw ultima;
    }

    @Override
    public void estornar(String referencia) {
        interno.estornar(referencia);
    }
}
