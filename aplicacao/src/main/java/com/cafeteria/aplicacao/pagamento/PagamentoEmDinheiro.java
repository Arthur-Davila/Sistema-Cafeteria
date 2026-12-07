package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Transacao;

/** Dinheiro em espécie: sempre aprovado; a entrada no caixa é registrada pelo PagamentoServico. */
public class PagamentoEmDinheiro extends EstrategiaDePagamentoBase {

    public PagamentoEmDinheiro() {
        super(FormaDePagamento.DINHEIRO);
    }

    @Override
    protected ResultadoDaCobranca autorizar(Dinheiro valor, String chaveDeIdempotencia, ClienteId clienteId) {
        return ResultadoDaCobranca.aprovada(null);
    }

    @Override
    protected void desfazer(Transacao transacao) {
        // devolução em espécie é feita pelo funcionário no balcão; nada a chamar em sistemas externos
    }
}
