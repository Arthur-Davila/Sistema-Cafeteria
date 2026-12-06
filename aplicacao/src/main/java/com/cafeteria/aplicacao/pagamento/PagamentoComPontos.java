package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

public class PagamentoComPontos extends EstrategiaDePagamentoBase {

    private final PortaDaCarteiraDeFidelidade carteira;

    public PagamentoComPontos(PortaDaCarteiraDeFidelidade carteira) {
        super(FormaDePagamento.PONTOS_FIDELIDADE);
        this.carteira = carteira;
    }

    @Override
    protected ResultadoDaCobranca autorizar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId) {
        if (clienteId == null) {
            return ResultadoDaCobranca.recusada("Identifique o cliente para pagar com pontos.");
        }
        if (carteira.saldoEmReais(clienteId).compareTo(valor) < 0) {
            return ResultadoDaCobranca.recusada("Saldo de fidelidade insuficiente.");
        }
        carteira.debitar(clienteId, valor, chaveDeIdempotencia);
        return ResultadoDaCobranca.aprovada(null);
    }

    @Override
    protected void desfazer(Transacao transacao) {
        carteira.devolver(transacao.clienteId(), transacao.valor(), "estorno-" + transacao.chaveDeIdempotencia());
    }
}
