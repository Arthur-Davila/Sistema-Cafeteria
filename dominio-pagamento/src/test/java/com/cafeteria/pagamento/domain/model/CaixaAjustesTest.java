package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F06: sangria e suprimento durante o turno entram na conta do valor esperado em gaveta. */
class CaixaAjustesTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");
    final FuncionarioId operador = FuncionarioId.novo();

    Caixa caixaComCentoEMaisCinquentaDeVendas() {
        Caixa caixa = Caixa.abrir(operador, Dinheiro.reais(100), AGORA);
        caixa.registrarEntradaEmDinheiro(PedidoId.novo(), Dinheiro.reais(50), AGORA);
        return caixa;
    }

    @Test
    void sangriaReduzOEsperadoEmGaveta() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        caixa.registrarSangria(Dinheiro.reais(80), "Levar ao cofre", operador, AGORA);

        assertEquals(Dinheiro.reais(70), caixa.valorEsperadoEmGaveta());
        assertEquals(Dinheiro.reais(80), caixa.totalDeSangrias());
        assertEquals(1, caixa.ajustes().size());
        assertEquals(TipoDeAjuste.SANGRIA, caixa.ajustes().get(0).tipo());
    }

    @Test
    void suprimentoAumentaOEsperadoEmGaveta() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        caixa.registrarSuprimento(Dinheiro.reais(20), "Moedas para troco", operador, AGORA);

        assertEquals(Dinheiro.reais(170), caixa.valorEsperadoEmGaveta());
        assertEquals(Dinheiro.reais(20), caixa.totalDeSuprimentos());
    }

    @Test
    void fecharComSangriaConsideradaNaoGeraQuebra() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        caixa.registrarSangria(Dinheiro.reais(80), "Levar ao cofre", operador, AGORA);
        caixa.fechar(Dinheiro.reais(70), AGORA);

        assertTrue(caixa.quebra().isEmpty());
    }

    @Test
    void sangriaMaiorQueOQueHaNaGavetaEhRecusada() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSangria(Dinheiro.reais(151), "Levar ao cofre", operador, AGORA));
    }

    @Test
    void sangriaExigeValorPositivoEMotivo() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSangria(Dinheiro.ZERO, "Levar ao cofre", operador, AGORA));
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSangria(Dinheiro.reais(10), "  ", operador, AGORA));
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSuprimento(Dinheiro.reais(10), "ok", operador, AGORA));
    }

    @Test
    void caixaFechadoNaoAceitaSangriaNemSuprimento() {
        Caixa caixa = caixaComCentoEMaisCinquentaDeVendas();
        caixa.fechar(Dinheiro.reais(150), AGORA);
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSangria(Dinheiro.reais(10), "Levar ao cofre", operador, AGORA));
        assertThrows(RegraDeNegocioException.class,
                () -> caixa.registrarSuprimento(Dinheiro.reais(10), "Moedas para troco", operador, AGORA));
    }
}
