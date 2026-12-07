package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.aplicacao.testes.Cenario;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.Pedido;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** F06.7: consulta de transações e movimentações de caixa por período. */
class ConsultaFinanceiraServicoTest {

    final Cenario c = new Cenario();
    final ConsultaFinanceiraServico consulta = new ConsultaFinanceiraServico(c.pagamentos, c.caixas);

    void vendaEmDinheiro(Caixa caixa, String chave) {
        Pedido pedido = c.pedidoServico.iniciar(Canal.BALCAO, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 1);
        c.checkout.pagar(pedido.id(), List.of(new ParcelaDePagamento(FormaDePagamento.DINHEIRO,
                Dinheiro.reais(10), chave, null, caixa.id())));
    }

    @Test
    void listaSomenteTransacoesEMovimentosDentroDoPeriodo() {
        Instant inicio = c.relogio.instant();
        Caixa caixa = c.caixaServico.abrir(FuncionarioId.novo(), Dinheiro.reais(100));
        vendaEmDinheiro(caixa, "a");
        c.relogio.avancar(Duration.ofHours(2));
        Instant meio = c.relogio.instant();
        vendaEmDinheiro(caixa, "b");

        assertEquals(2, consulta.transacoesDoPeriodo(inicio, meio.plusSeconds(1)).size());
        assertEquals(1, consulta.transacoesDoPeriodo(inicio, meio).size());
        assertEquals(1, consulta.transacoesDoPeriodo(meio, meio.plusSeconds(1)).size());
        assertEquals(1, consulta.movimentacoesDeCaixaDoPeriodo(inicio, meio).size());
        assertEquals(2, consulta.movimentacoesDeCaixaDoPeriodo(inicio, meio.plusSeconds(1)).size());
    }

    @Test
    void periodoInvalidoEhRecusado() {
        Instant agora = c.relogio.instant();
        assertThrows(RegraDeNegocioException.class, () -> consulta.transacoesDoPeriodo(agora, agora));
        assertThrows(RegraDeNegocioException.class, () -> consulta.movimentacoesDeCaixaDoPeriodo(agora.plusSeconds(1), agora));
    }
}
