package com.cafeteria.aplicacao.padroes;

import com.cafeteria.aplicacao.pagamento.GatewayDeCartaoComNovaTentativa;
import com.cafeteria.aplicacao.pagamento.GatewayDeCartaoComRegistro;
import com.cafeteria.aplicacao.pagamento.PagamentoComCartao;
import com.cafeteria.aplicacao.pagamento.PagamentoEmDinheiro;
import com.cafeteria.aplicacao.pagamento.PortaDoGatewayDeCartao;
import com.cafeteria.aplicacao.pagamento.ResultadoDaCobranca;
import com.cafeteria.aplicacao.pedido.CardapioComCache;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.testes.RelogioMutavel;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.TipoEstacao;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testes dos padrões Template Method, Decorator e Proxy da parte 1 (F04/F06). */
class PadroesDeProjetoTest {

    // ---- Template Method ---------------------------------------------------------------------------------------

    @Test
    void templateMethodRecusaValorZeroEmQualquerForma() {
        ResultadoDaCobranca r = new PagamentoEmDinheiro().cobrar(Dinheiro.ZERO, "k", null);
        assertFalse(r.aprovada());
        ResultadoDaCobranca c = new PagamentoComCartao(new GatewayInstavel(0)).cobrar(Dinheiro.ZERO, "k", null);
        assertFalse(c.aprovada());
    }

    @Test
    void templateMethodNaoEstornaTransacaoDeOutraForma() {
        PagamentoEmDinheiro dinheiro = new PagamentoEmDinheiro();
        assertThrows(IllegalArgumentException.class, () -> dinheiro.estornar(null));
    }

    // ---- Decorator ---------------------------------------------------------------------------------------------

    static class GatewayInstavel implements PortaDoGatewayDeCartao {
        final AtomicInteger chamadas = new AtomicInteger();
        final int falhasAntesDeAprovar;
        String ultimaChave;

        GatewayInstavel(int falhasAntesDeAprovar) {
            this.falhasAntesDeAprovar = falhasAntesDeAprovar;
        }

        @Override
        public Resposta autorizar(Dinheiro valor, String chave) {
            ultimaChave = chave;
            if (chamadas.incrementAndGet() <= falhasAntesDeAprovar) {
                throw new IllegalStateException("timeout");
            }
            return new Resposta(true, "REF-" + chave, null);
        }

        @Override
        public void estornar(String referencia) {
        }
    }

    @Test
    void decoratorRepeteAChamadaComAMesmaChaveDeIdempotencia() {
        GatewayInstavel real = new GatewayInstavel(2);
        PortaDoGatewayDeCartao gateway = new GatewayDeCartaoComNovaTentativa(new GatewayDeCartaoComRegistro(real), 3);

        PortaDoGatewayDeCartao.Resposta r = gateway.autorizar(Dinheiro.reais(10), "chave-1");

        assertTrue(r.aprovada());
        assertEquals(3, real.chamadas.get());
        assertEquals("chave-1", real.ultimaChave);
    }

    @Test
    void decoratorDesisteDepoisDeEsgotarAsTentativas() {
        GatewayInstavel real = new GatewayInstavel(5);
        PortaDoGatewayDeCartao gateway = new GatewayDeCartaoComNovaTentativa(real, 2);
        assertThrows(IllegalStateException.class, () -> gateway.autorizar(Dinheiro.reais(10), "k"));
        assertEquals(2, real.chamadas.get());
    }

    @Test
    void decoratorNaoRepeteRecusaDeNegocio() {
        AtomicInteger chamadas = new AtomicInteger();
        PortaDoGatewayDeCartao recusa = new PortaDoGatewayDeCartao() {
            public Resposta autorizar(Dinheiro v, String k) {
                chamadas.incrementAndGet();
                return new Resposta(false, null, "sem limite");
            }

            public void estornar(String r) {
            }
        };
        PortaDoGatewayDeCartao gateway = new GatewayDeCartaoComNovaTentativa(new GatewayDeCartaoComRegistro(recusa), 3);
        assertFalse(gateway.autorizar(Dinheiro.reais(10), "k").aprovada());
        assertEquals(1, chamadas.get());
    }

    // ---- Proxy -------------------------------------------------------------------------------------------------

    @Test
    void proxyGuardaOProdutoPorUmTempoELogoDepoisConsultaDeNovo() {
        RelogioMutavel relogio = new RelogioMutavel(Instant.parse("2026-12-01T10:00:00Z"));
        ProdutoId id = ProdutoId.novo();
        AtomicInteger consultas = new AtomicInteger();
        ProdutoDoCardapio produtoEsperado = new ProdutoDoCardapio(
                id, "Café", Dinheiro.reais(5), 2, TipoEstacao.BAR, true);
        PortaDeCardapio real = new PortaDeCardapio() {
            @Override
            public List<ProdutoDoCardapio> listar() {
                return List.of(produtoEsperado);
            }

            @Override
            public Optional<ProdutoDoCardapio> buscar(ProdutoId produto) {
                consultas.incrementAndGet();
                return Optional.of(produtoEsperado);
            }
        };
        CardapioComCache proxy = new CardapioComCache(real, Duration.ofMinutes(1), relogio);

        proxy.buscar(id);
        proxy.buscar(id);
        assertEquals(1, consultas.get());

        relogio.avancar(Duration.ofSeconds(61));
        proxy.buscar(id);
        assertEquals(2, consultas.get());

        proxy.invalidar();
        proxy.buscar(id);
        assertEquals(3, consultas.get());
    }
}
