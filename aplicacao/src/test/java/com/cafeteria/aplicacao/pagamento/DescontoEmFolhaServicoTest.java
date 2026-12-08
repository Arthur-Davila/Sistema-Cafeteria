package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.aplicacao.testes.Cenario;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.Pedido;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F06 RN5: o gerente desconta a falta de caixa da folha do operador. */
class DescontoEmFolhaServicoTest {

    final Cenario c = new Cenario();
    final FuncionarioId operador = FuncionarioId.novo();
    final FuncionarioId gerente = FuncionarioId.novo();

    /** Caixa fechado com falta de R$ 5 e já justificado pelo gerente. */
    Caixa caixaComFaltaJustificada() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        Pedido venda = c.pedidoServico.iniciar(Canal.BALCAO, null);
        c.pedidoServico.adicionarItem(venda.id(), c.cappuccino.id(), 5);
        c.checkout.pagar(venda.id(), List.of(new ParcelaDePagamento(FormaDePagamento.DINHEIRO,
                Dinheiro.reais(50), "chave-venda", null, caixa.id())));
        c.caixaServico.fechar(caixa.id(), Dinheiro.reais(145));
        return c.caixaServico.justificarQuebra(caixa.id(), gerente, "Troco entregue a mais ao cliente da mesa 4");
    }

    @Test
    void gerenteDescontaAFaltaDoOperadorDepoisDeJustificar() {
        Caixa caixa = caixaComFaltaJustificada();

        DescontoEmFolha desconto = c.descontoServico.descontarQuebra(caixa.id(), gerente, Dinheiro.reais(5),
                "Falta de caixa por erro de troco");

        assertEquals(StatusDoDesconto.PENDENTE, desconto.status());
        assertEquals(operador, desconto.operadorId());
        assertEquals(List.of(desconto.id()),
                c.descontoServico.listarDoOperador(operador).stream().map(DescontoEmFolha::id).toList());
    }

    @Test
    void quebraNaoJustificadaNaoPodeSerDescontada() {
        Caixa caixa = c.caixaServico.abrir(operador, Dinheiro.reais(100));
        c.caixaServico.fechar(caixa.id(), Dinheiro.reais(95));

        assertThrows(RegraDeNegocioException.class, () -> c.descontoServico.descontarQuebra(caixa.id(), gerente,
                Dinheiro.reais(5), "Falta de caixa por erro de troco"));
    }

    @Test
    void umaQuebraTemNoMaximoUmDescontoVigente() {
        Caixa caixa = caixaComFaltaJustificada();
        DescontoEmFolha primeiro = c.descontoServico.descontarQuebra(caixa.id(), gerente, Dinheiro.reais(3),
                "Desconto parcial da falta de caixa");

        assertThrows(RegraDeNegocioException.class, () -> c.descontoServico.descontarQuebra(caixa.id(), gerente,
                Dinheiro.reais(2), "Segundo desconto da mesma falta"));

        c.descontoServico.cancelar(primeiro.id(), gerente, "Decisão revista pelo gerente");
        DescontoEmFolha novo = c.descontoServico.descontarQuebra(caixa.id(), gerente, Dinheiro.reais(5),
                "Desconto da falta inteira de caixa");
        assertEquals(StatusDoDesconto.PENDENTE, novo.status());
    }

    @Test
    void descontoAplicadoNaFolhaNaoPodeMaisSerCancelado() {
        Caixa caixa = caixaComFaltaJustificada();
        DescontoEmFolha desconto = c.descontoServico.descontarQuebra(caixa.id(), gerente, Dinheiro.reais(5),
                "Falta de caixa por erro de troco");

        assertEquals(StatusDoDesconto.APLICADO, c.descontoServico.aplicar(desconto.id()).status());
        assertThrows(RegraDeNegocioException.class,
                () -> c.descontoServico.cancelar(desconto.id(), gerente, "Tentando desfazer depois"));
    }

    @Test
    void caixaOuDescontoInexistenteDaErroDeNaoEncontrado() {
        assertThrows(RecursoNaoEncontradoException.class, () -> c.descontoServico.descontarQuebra(CaixaId.novo(),
                gerente, Dinheiro.reais(5), "Falta de caixa por erro de troco"));
        assertThrows(RecursoNaoEncontradoException.class, () -> c.descontoServico.buscar(DescontoId.novo()));
    }

    @Test
    void consultaPorPeriodoUsaIntervaloFechadoNoInicioEAbertoNoFim() {
        Caixa caixa = caixaComFaltaJustificada();
        Instant criacao = c.relogio.instant();
        c.descontoServico.descontarQuebra(caixa.id(), gerente, Dinheiro.reais(5), "Falta de caixa por erro de troco");

        assertEquals(1, c.descontoServico.listarDoPeriodo(criacao, criacao.plus(Duration.ofHours(1))).size());
        assertEquals(0, c.descontoServico.listarDoPeriodo(criacao.minus(Duration.ofHours(1)), criacao).size());
        assertThrows(RegraDeNegocioException.class, () -> c.descontoServico.listarDoPeriodo(criacao, criacao));
        assertTrue(c.descontoServico.listarTodos().size() == 1);
    }
}
