package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

public class PagamentoComCartao extends EstrategiaDePagamentoBase {

    private final PortaDoGatewayDeCartao gateway;

    public PagamentoComCartao(PortaDoGatewayDeCartao gateway) {
        super(FormaDePagamento.CARTAO_CREDITO);
        this.gateway = gateway;
    }

    @Override
    protected ResultadoDaCobranca autorizar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId) {
        PortaDoGatewayDeCartao.Resposta resposta = gateway.autorizar(valor, chaveDeIdempotencia);
        return resposta.aprovada()
                ? ResultadoDaCobranca.aprovada(resposta.referencia())
                : ResultadoDaCobranca.recusada(resposta.motivoDaRecusa());
    }

    @Override
    protected void desfazer(Transacao transacao) {
        gateway.estornar(transacao.referenciaExterna());
    }
}
