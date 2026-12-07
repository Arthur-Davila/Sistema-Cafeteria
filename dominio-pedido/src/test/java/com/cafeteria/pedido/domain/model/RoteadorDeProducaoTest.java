package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RN1 do F04: roteamento por capacidade (fila de espera acima de 15 minutos). */
class RoteadorDeProducaoTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");
    final RoteadorDeProducao roteador = new RoteadorDeProducao();

    static Pedido pedido(int minutosBar, int minutosCozinha) {
        Pedido pedido = Pedido.novo(Canal.APP, null, AGORA);
        if (minutosBar > 0) {
            pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Cappuccino", Dinheiro.reais(12), 1, minutosBar, TipoEstacao.BAR));
        }
        if (minutosCozinha > 0) {
            pedido.adicionarItem(new ItemPedido(ProdutoId.novo(), "Pão de queijo", Dinheiro.reais(6), 1, minutosCozinha, TipoEstacao.COZINHA));
        }
        return pedido;
    }

    static EstacaoDeProducao estacaoComEspera(TipoEstacao tipo, int minutos) {
        EstacaoDeProducao estacao = EstacaoDeProducao.nova(tipo.name(), tipo);
        if (minutos > 0) {
            estacao.enfileirar(PedidoId.novo(), minutos, AGORA);
        }
        return estacao;
    }

    @Test
    void cadaItemVaiParaAEstacaoDoSeuTipo() {
        EstacaoDeProducao bar = estacaoComEspera(TipoEstacao.BAR, 0);
        EstacaoDeProducao cozinha = estacaoComEspera(TipoEstacao.COZINHA, 0);

        ResultadoDoRoteamento resultado = roteador.rotear(pedido(4, 6), List.of(bar, cozinha));

        assertEquals(4, resultado.minutosPorEstacao().get(bar.id()));
        assertEquals(6, resultado.minutosPorEstacao().get(cozinha.id()));
        assertFalse(resultado.filaDeEspera());
    }

    @Test
    void oPrazoEstimadoEOMaiorTempoEntreAsEstacoesSomadoAEsperaAtual() {
        EstacaoDeProducao bar = estacaoComEspera(TipoEstacao.BAR, 5);
        EstacaoDeProducao cozinha = estacaoComEspera(TipoEstacao.COZINHA, 0);

        ResultadoDoRoteamento resultado = roteador.rotear(pedido(4, 6), List.of(bar, cozinha));

        assertEquals(9, resultado.minutosEstimados()); // bar: 5 + 4 = 9; cozinha: 0 + 6 = 6
    }

    @Test
    void estacaoComMaisDe15MinutosDeEsperaEnviaOPedidoParaAFilaDeEspera() {
        EstacaoDeProducao bar = estacaoComEspera(TipoEstacao.BAR, 16);

        ResultadoDoRoteamento resultado = roteador.rotear(pedido(4, 0), List.of(bar));

        assertTrue(resultado.filaDeEspera());
        assertEquals(20, resultado.minutosEstimados());
    }

    @Test
    void exatamente15MinutosDeEsperaAindaNaoEstaLotada() {
        EstacaoDeProducao bar = estacaoComEspera(TipoEstacao.BAR, 15);

        ResultadoDoRoteamento resultado = roteador.rotear(pedido(4, 0), List.of(bar));

        assertFalse(resultado.filaDeEspera());
    }

    @Test
    void escolheAEstacaoComMenorEspera() {
        EstacaoDeProducao cheia = estacaoComEspera(TipoEstacao.BAR, 10);
        EstacaoDeProducao livre = estacaoComEspera(TipoEstacao.BAR, 2);

        ResultadoDoRoteamento resultado = roteador.rotear(pedido(3, 0), List.of(cheia, livre));

        assertTrue(resultado.minutosPorEstacao().containsKey(livre.id()));
        assertFalse(resultado.minutosPorEstacao().containsKey(cheia.id()));
    }

    @Test
    void ignoraEstacoesInativas() {
        EstacaoDeProducao inativa = estacaoComEspera(TipoEstacao.BAR, 0);
        inativa.desativar();

        assertThrows(RegraDeNegocioException.class, () -> roteador.rotear(pedido(3, 0), List.of(inativa)));
    }

    @Test
    void semEstacaoDoTipoNecessarioNaoHaRoteamento() {
        EstacaoDeProducao bar = estacaoComEspera(TipoEstacao.BAR, 0);

        assertThrows(RegraDeNegocioException.class, () -> roteador.rotear(pedido(3, 5), List.of(bar)));
    }
}
