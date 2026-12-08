package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** F06 RN5: desconto da falta de caixa na folha do operador, decidido pelo gerente. */
class DescontoEmFolhaTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");
    final FuncionarioId operador = FuncionarioId.novo();
    final FuncionarioId gerente = FuncionarioId.novo();

    /** Caixa fechado com falta de R$ 10 (esperado 150, contado 140). */
    Caixa caixaComFalta(boolean justificada) {
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(50), AGORA);
        caixa.fechar(Dinheiro.reais(140), AGORA);
        if (justificada) {
            caixa.justificarQuebra(gerente, "Troco entregue a mais ao cliente");
        }
        return caixa;
    }

    @Test
    void gerenteRegistraODescontoDaFaltaJustificada() {
        Caixa caixa = caixaComFalta(true);
        DescontoEmFolha desconto = DescontoEmFolha.registrar(caixa, Dinheiro.reais(10), gerente,
                "Falta de caixa por erro de troco", AGORA);

        assertEquals(StatusDoDesconto.PENDENTE, desconto.status());
        assertEquals(Dinheiro.reais(10), desconto.valor());
        assertEquals(operador, desconto.operadorId());
        assertEquals(caixa.id(), desconto.caixaId());
        assertEquals(gerente, desconto.decididoPor());
    }

    @Test
    void podeDescontarMenosQueAFaltaMasNuncaMais() {
        Caixa caixa = caixaComFalta(true);
        assertNotNull(DescontoEmFolha.registrar(caixa, Dinheiro.reais(4), gerente, "Desconto parcial da falta", AGORA));
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixa, Dinheiro.reais(11), gerente, "Mais do que faltou", AGORA));
    }

    @Test
    void valorZeroOuNegativoEhRecusado() {
        Caixa caixa = caixaComFalta(true);
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixa, Dinheiro.ZERO, gerente, "Falta de caixa por erro", AGORA));
    }

    @Test
    void naoDescontaAntesDeJustificarAQuebra() {
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixaComFalta(false), Dinheiro.reais(10), gerente,
                        "Falta de caixa por erro", AGORA));
    }

    @Test
    void naoDescontaDeCaixaAbertoNemDeCaixaSemQuebra() {
        Caixa aberto = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(aberto, Dinheiro.reais(1), gerente, "Falta de caixa por erro", AGORA));

        Caixa semQuebra = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        semQuebra.fechar(Dinheiro.reais(100), AGORA);
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(semQuebra, Dinheiro.reais(1), gerente, "Falta de caixa por erro", AGORA));
    }

    @Test
    void sobraDeDinheiroNaoPodeSerDescontada() {
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.fechar(Dinheiro.reais(105), AGORA);
        caixa.justificarQuebra(gerente, "Cliente deixou o troco de gorjeta");
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixa, Dinheiro.reais(5), gerente, "Sobra não se desconta", AGORA));
    }

    @Test
    void gerenteNaoDecideODescontoDaPropriaQuebra() {
        Caixa caixa = Caixa.abrir(gerente, Dinheiro.reais(100), AGORA);
        caixa.fechar(Dinheiro.reais(90), AGORA);
        caixa.justificarQuebra(gerente, "Troco entregue a mais ao cliente");
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixa, Dinheiro.reais(10), gerente, "Falta de caixa por erro", AGORA));
    }

    @Test
    void motivoCurtoEhRecusado() {
        Caixa caixa = caixaComFalta(true);
        assertThrows(RegraDeNegocioException.class,
                () -> DescontoEmFolha.registrar(caixa, Dinheiro.reais(10), gerente, "ok", AGORA));
    }

    @Test
    void descontoPendentePodeSerAplicadoNaFolha() {
        DescontoEmFolha desconto = DescontoEmFolha.registrar(caixaComFalta(true), Dinheiro.reais(10), gerente,
                "Falta de caixa por erro de troco", AGORA);
        desconto.aplicar(AGORA.plusSeconds(60));

        assertEquals(StatusDoDesconto.APLICADO, desconto.status());
        assertEquals(AGORA.plusSeconds(60), desconto.atualizadoEm());
        assertThrows(RegraDeNegocioException.class, () -> desconto.aplicar(AGORA));
    }

    @Test
    void gerentePodeCancelarODescontoPendenteComMotivo() {
        DescontoEmFolha desconto = DescontoEmFolha.registrar(caixaComFalta(true), Dinheiro.reais(10), gerente,
                "Falta de caixa por erro de troco", AGORA);
        assertThrows(RegraDeNegocioException.class, () -> desconto.cancelar(gerente, "curto", AGORA));

        desconto.cancelar(gerente, "Diferença encontrada depois", AGORA);
        assertEquals(StatusDoDesconto.CANCELADO, desconto.status());
        assertEquals("Diferença encontrada depois", desconto.motivoDoCancelamento());
    }

    @Test
    void descontoJaAplicadoNaoPodeSerCancelado() {
        DescontoEmFolha desconto = DescontoEmFolha.registrar(caixaComFalta(true), Dinheiro.reais(10), gerente,
                "Falta de caixa por erro de troco", AGORA);
        desconto.aplicar(AGORA);
        assertThrows(RegraDeNegocioException.class,
                () -> desconto.cancelar(gerente, "Tentando reverter depois", AGORA));
    }
}
