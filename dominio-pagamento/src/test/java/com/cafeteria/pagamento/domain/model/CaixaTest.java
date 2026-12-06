package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RN3 do F06: conciliação e quebra de caixa. */
class CaixaTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    static Caixa caixaComVendasEmDinheiro() {
        Caixa caixa = Caixa.abrir(FuncionarioId.novo(), Dinheiro.reais(100), AGORA);
        caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(30), AGORA);
        caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(20), AGORA);
        return caixa;
    }

    @Test
    void valorEsperadoEmGavetaIncluiOValorInicial() {
        assertEquals(Dinheiro.reais(150), caixaComVendasEmDinheiro().valorEsperadoEmGaveta());
    }

    @Test
    void fecharComOValorCertoNaoGeraQuebra() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(150), AGORA);

        assertEquals(StatusDoCaixa.FECHADO, caixa.status());
        assertTrue(caixa.quebra().isEmpty());
        assertFalse(caixa.pendenteDeJustificativa());
    }

    @Test
    void faltaNaGavetaGeraQuebraNegativaPendenteDeJustificativa() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(140), AGORA);

        assertEquals(new BigDecimal("-10.00"), caixa.quebra().orElseThrow().diferenca());
        assertTrue(caixa.pendenteDeJustificativa());
    }

    @Test
    void sobraNaGavetaGeraQuebraPositiva() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(155), AGORA);

        assertEquals(new BigDecimal("5.00"), caixa.quebra().orElseThrow().diferenca());
    }

    @Test
    void gerenteJustificaAQuebraPorEscrito() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(140), AGORA);
        FuncionarioId gerente = FuncionarioId.novo();

        caixa.justificarQuebra(gerente, "Troco dado a maior para um cliente");

        assertFalse(caixa.pendenteDeJustificativa());
        assertEquals(gerente, caixa.quebra().orElseThrow().justificadaPor());
    }

    @Test
    void justificativaCurtaOuVaziaERejeitada() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(140), AGORA);

        assertThrows(RegraDeNegocioException.class, () -> caixa.justificarQuebra(FuncionarioId.novo(), "ok"));
        assertThrows(RegraDeNegocioException.class, () -> caixa.justificarQuebra(FuncionarioId.novo(), null));
        assertTrue(caixa.pendenteDeJustificativa());
    }

    @Test
    void naoHaQuebraParaJustificarQuandoOCaixaBateu() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(150), AGORA);

        assertThrows(RegraDeNegocioException.class,
                () -> caixa.justificarQuebra(FuncionarioId.novo(), "Justificativa longa o bastante"));
    }

    @Test
    void caixaFechadoNaoAceitaEntradasNemNovoFechamento() {
        Caixa caixa = caixaComVendasEmDinheiro();
        caixa.fechar(Dinheiro.reais(150), AGORA);

        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(5), AGORA));
        assertThrows(RegraDeNegocioException.class, () -> caixa.fechar(Dinheiro.reais(150), AGORA));
    }
}
