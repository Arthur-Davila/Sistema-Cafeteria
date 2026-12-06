package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.aplicacao.testes.Cenario;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F06 RN3: abertura, conciliação e quebra de caixa. */
class CaixaServicoTest {

    final Cenario c = new Cenario();
    final FuncionarioId operador = FuncionarioId.novo();

    void vendaEmDinheiro(Caixa caixa, int cappuccinos, String chave) {
        Pedido pedido = c.pedidoServico.iniciar(Canal.BALCAO, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), cappuccinos);
        c.checkout.pagar(pedido.id(), List.of(new ParcelaDePagamento(FormaDePagamento.DINHEIRO,
                Dinheiro.reais(10L * cappuccinos), chave, null, caixa.id())));
    }

    @Test
    void operadorNaoPodeAbrirDoisCaixasAoMesmoTempo() {
        c.caixaServico.abrir(operador, Dinheiro.reais(100));
        assertThrows(RegraDeNegocioException.class, () -> c.caixaServico.abrir(operador, Dinheiro.reais(50)));
    }

    @Test
    void vendasEmDinheiroEntramNoCaixaEFechamentoQueBateNaoTemQuebra() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        vendaEmDinheiro(caixa, 2, "v1"); // R$ 20
        vendaEmDinheiro(caixa, 3, "v2"); // R$ 30

        Caixa fechado = c.caixaServico.fechar(caixa.id(), Dinheiro.reais(150));

        assertEquals(Dinheiro.reais(150), fechado.valorEsperadoEmGaveta());
        assertTrue(fechado.quebra().isEmpty());
    }

    @Test
    void divergenciaNoFechamentoGeraQuebraQueExigeJustificativaDoGerente() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        vendaEmDinheiro(caixa, 5, "v1"); // R$ 50

        Caixa fechado = c.caixaServico.fechar(caixa.id(), Dinheiro.reais(145));
        assertEquals(new BigDecimal("-5.00"), fechado.quebra().orElseThrow().diferenca());
        assertTrue(fechado.pendenteDeJustificativa());

        Caixa justificado = c.caixaServico.justificarQuebra(caixa.id(), FuncionarioId.novo(),
                "Troco entregue a mais ao cliente da mesa 4");
        assertFalse(justificado.pendenteDeJustificativa());
    }

    @Test
    void pagamentoComCartaoNaoEntraNaConciliacaoDoDinheiro() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        Pedido pedido = c.pedidoServico.iniciar(Canal.BALCAO, null);
        c.pedidoServico.adicionarItem(pedido.id(), c.cappuccino.id(), 2);
        c.checkout.pagar(pedido.id(), List.of(new ParcelaDePagamento(FormaDePagamento.CARTAO_CREDITO,
                Dinheiro.reais(20), "c1", null, caixa.id())));

        assertEquals(Dinheiro.ZERO, c.caixaServico.buscar(caixa.id()).totalEmDinheiro());
    }

    @Test
    void depoisDeFecharOOperadorPodeAbrirUmNovoCaixa() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        c.caixaServico.fechar(caixa.id(), Dinheiro.reais(100));

        Caixa novo = c.caixaServico.abrir(operador, Dinheiro.reais(80));
        assertEquals(Dinheiro.reais(80), novo.valorInicial());
    }
}
