package com.cafeteria.aplicacao.promocoes.service;

import com.cafeteria.aplicacao.promocoes.model.ResultadoCarrinho;
import com.cafeteria.aplicacao.promocoes.port.CampanhaRepository;
import com.cafeteria.aplicacao.promocoes.port.CarrinhoRepository;
import com.cafeteria.aplicacao.promocoes.port.CupomRepository;
import com.cafeteria.aplicacao.promocoes.port.CupomUsoRepository;
import com.cafeteria.aplicacao.promocoes.port.OcupacaoLojaPort;
import com.cafeteria.aplicacao.promocoes.port.OcupacaoLojaPort;
import com.cafeteria.aplicacao.promocoes.service.PedidoPromocaoServico;
import com.cafeteria.aplicacao.testes.Cenario;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.StatusPedido;
import com.cafeteria.promocoes.domain.model.Campanha;
import com.cafeteria.promocoes.domain.model.Carrinho;
import com.cafeteria.promocoes.domain.model.Cupom;
import com.cafeteria.promocoes.domain.model.CupomUso;
import com.cafeteria.promocoes.domain.model.ModalidadeDesconto;
import com.cafeteria.promocoes.domain.model.TipoCupom;
import com.cafeteria.promocoes.domain.model.TipoPromocao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromocaoDomainRulesTest {
    @Test
    void leveTresPagueDoisZeraUmItemEmCadaGrupoDeTres() {
        Fixtures fixtures = new Fixtures();
        fixtures.criarCarrinhoComItens();
        fixtures.service.criarCampanha(
                "Leve 3", TipoPromocao.LEVE_3_PAGUE_2, ModalidadeDesconto.EXCLUSIVA,
                null, null, null, null, Set.of(1L, 2L, 3L, 4L, 5L, 6L),
                null, null, null, null, null, null);

        ResultadoCarrinho resultado = fixtures.service.calcular("C1");

        assertEquals(new BigDecimal("120.00"), resultado.subtotal());
        assertEquals(new BigDecimal("20.00"), resultado.descontosCampanhas());
        assertEquals(new BigDecimal("100.00"), resultado.total());
    }

    @Test
    void cupomExigeSubtotalValidadeLimiteEUnicidadePorCpf() {
        Fixtures fixtures = new Fixtures();
        fixtures.criarCarrinhoComItens();
        Cupom cupom = fixtures.service.criarCupom(
                "ALMOCO10", TipoCupom.PERCENTUAL, new BigDecimal("10"),
                new BigDecimal("100"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), 10);

        ResultadoCarrinho aplicado = fixtures.service.aplicarCupom("C1", "ALMOCO10");
        assertEquals(new BigDecimal("12.00"), aplicado.descontoCupom());

        fixtures.service.finalizar("C1");
        assertThrows(IllegalStateException.class,
                () -> fixtures.service.aplicarCupom("C1", "ALMOCO10"));
    }

    @Test
    void happyHourExigeHorarioBaixaOcupacaoEBebidaElegivel() {
        Fixtures fixtures = new Fixtures();
        fixtures.service.criarCarrinho("C1", "12345678901");
        fixtures.service.substituirItens("C1", List.of(
                new PromocaoService.ItemCarrinhoRequest(
                        10L, "Cafe", "bebidas", new BigDecimal("10.00"), 1)));
        fixtures.service.criarCampanha(
                "Happy Hour", TipoPromocao.HAPPY_HOUR, ModalidadeDesconto.EXCLUSIVA,
                null, null, new BigDecimal("20"), null, Set.of(10L),
                null, null, null, "bebidas",
                LocalTime.of(15, 0), LocalTime.of(17, 0));
        fixtures.service.atualizarOcupacao(5, 20);

        ResultadoCarrinho resultado = fixtures.service.calcular("C1");

        assertTrue(resultado.happyHourAplicado());
        assertEquals(new BigDecimal("2.00"), resultado.descontosCampanhas());
        assertEquals(new BigDecimal("8.00"), resultado.total());
    }

    @Test
    void campanhaECupomSaoAplicadosAoPedidoEPagamentoReal() {
        Fixtures fixtures = new Fixtures();
        Cenario cenario = new Cenario();
        ClienteId cliente = ClienteId.novo();
        var pedido = cenario.pedidoServico.iniciar(Canal.APP, cliente);
        cenario.pedidoServico.adicionarItem(pedido.id(), cenario.cappuccino.id(), 1);
        fixtures.service.criarCampanha(
                "Desconto café", TipoPromocao.PERCENTUAL, ModalidadeDesconto.CUMULATIVA,
                null, null, new BigDecimal("20"), null, Set.of(1L),
                null, null, null, null, null, null);
        fixtures.service.criarCupom(
                "CAFE10", TipoCupom.PERCENTUAL, new BigDecimal("10"),
                BigDecimal.ZERO, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 10);
        PedidoPromocaoServico pedidoPromocao = new PedidoPromocaoServico(
                cenario.pedidoServico, cenario.cardapio, fixtures.service, cenario.pagamentoServico);

        ResultadoCarrinho cotacao = pedidoPromocao.aplicarCupom(
                pedido.id(), "12345678901", "CAFE10");

        assertEquals(new BigDecimal("7.20"), cotacao.total());
        assertEquals(Dinheiro.de("7.20"), cenario.pedidoServico.buscar(pedido.id()).total());
        assertTrue(fixtures.usos.isEmpty());

        var resultadoPagamento = cenario.checkout.pagar(pedido.id(), List.of(
                new com.cafeteria.aplicacao.checkout.ParcelaDePagamento(
                        FormaDePagamento.CARTAO_CREDITO, Dinheiro.de("7.20"), "promo-order", cliente, null)));

        assertEquals(new BigDecimal("7.20"), resultadoPagamento.pagamento().valorTotal().valor());
        assertEquals(StatusPedido.RECEBIDO, resultadoPagamento.pedido().status());
        pedidoPromocao.registrarUsoDoCupom(pedido.id());
        assertEquals(1, fixtures.usos.size());

        var outroPedido = cenario.pedidoServico.iniciar(Canal.APP, cliente);
        cenario.pedidoServico.adicionarItem(outroPedido.id(), cenario.cappuccino.id(), 1);
        assertThrows(IllegalStateException.class, () -> pedidoPromocao.aplicarCupom(
                outroPedido.id(), "12345678901", "CAFE10"));
    }

    private static class Fixtures {
        final Map<Long, Campanha> campanhas = new HashMap<>();
        final Map<Long, Cupom> cupons = new HashMap<>();
        final Map<String, Carrinho> carrinhos = new HashMap<>();
        final List<CupomUso> usos = new ArrayList<>();
        final OcupacaoLoja ocupacao = new OcupacaoLoja();
        final Clock clock = Clock.fixed(
                Instant.parse("2026-12-06T16:00:00Z"), ZoneOffset.UTC);
        final PromocaoService service;

        Fixtures() {
            CampanhaRepository campanhaRepository = new CampanhaRepository() {
                @Override public List<Campanha> listar() { return new ArrayList<>(campanhas.values()); }
                @Override public Optional<Campanha> buscarPorId(Long id) { return Optional.ofNullable(campanhas.get(id)); }
                @Override public Campanha salvar(Campanha campanha) {
                    if (campanha.getId() == null) {
                        long id = campanhas.size() + 1L;
                        try {
                            java.lang.reflect.Field field = Campanha.class.getDeclaredField("id");
                            field.setAccessible(true);
                            field.set(campanha, id);
                        } catch (ReflectiveOperationException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    campanhas.put(campanha.getId(), campanha);
                    return campanha;
                }
            };
            CupomRepository cupomRepository = new CupomRepository() {
                @Override public List<Cupom> listar() { return new ArrayList<>(cupons.values()); }
                @Override public Optional<Cupom> buscarPorId(Long id) { return Optional.ofNullable(cupons.get(id)); }
                @Override public Optional<Cupom> buscarPorCodigo(String codigo) {
                    return cupons.values().stream().filter(c -> c.getCodigo().equalsIgnoreCase(codigo)).findFirst();
                }
                @Override public Cupom salvar(Cupom cupom) {
                    if (cupom.getId() == null) {
                        long id = cupons.size() + 1L;
                        try {
                            java.lang.reflect.Field field = Cupom.class.getDeclaredField("id");
                            field.setAccessible(true);
                            field.set(cupom, id);
                        } catch (ReflectiveOperationException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    cupons.put(cupom.getId(), cupom);
                    return cupom;
                }
            };
            CupomUsoRepository usoRepository = new CupomUsoRepository() {
                @Override public boolean existeUso(Long cupomId, String cpf) {
                    return usos.stream().anyMatch(u -> u.getCupomId().equals(cupomId) && u.getCpf().equals(cpf));
                }
                @Override public CupomUso salvar(CupomUso uso) { usos.add(uso); return uso; }
            };
            CarrinhoRepository carrinhoRepository = new CarrinhoRepository() {
                @Override public Optional<Carrinho> buscarPorId(String id) { return Optional.ofNullable(carrinhos.get(id)); }
                @Override public Carrinho salvar(Carrinho carrinho) { carrinhos.put(carrinho.getId(), carrinho); return carrinho; }
                @Override public void excluir(String id) { carrinhos.remove(id); }
            };
            service = new PromocaoService(campanhaRepository, cupomRepository, usoRepository,
                    carrinhoRepository, ocupacao, clock);
        }

        void criarCarrinhoComItens() {
            service.criarCarrinho("C1", "12345678901");
            service.substituirItens("C1", List.of(
                    new PromocaoService.ItemCarrinhoRequest(1L, "Cafe 10", "bebidas",
                            new BigDecimal("10.00"), 1),
                    new PromocaoService.ItemCarrinhoRequest(2L, "Cafe 20", "bebidas",
                            new BigDecimal("20.00"), 1),
                    new PromocaoService.ItemCarrinhoRequest(3L, "Cafe 30", "bebidas",
                            new BigDecimal("30.00"), 1),
                    new PromocaoService.ItemCarrinhoRequest(4L, "Cafe 40", "bebidas",
                            new BigDecimal("40.00"), 1),
                    new PromocaoService.ItemCarrinhoRequest(5L, "Cafe 10", "bebidas",
                            new BigDecimal("10.00"), 1),
                    new PromocaoService.ItemCarrinhoRequest(6L, "Cafe 10", "bebidas",
                            new BigDecimal("10.00"), 1)));
        }
    }

    private static class OcupacaoLoja implements OcupacaoLojaPort {
        int abertas;
        int capacidade = 20;
        @Override public int contarComandasAbertas() { return abertas; }
        @Override public int capacidadeDeComandas() { return capacidade; }
        @Override public void atualizarComandasAbertas(int quantidade) { abertas = quantidade; }
        @Override public void atualizarCapacidadeDeComandas(int valor) { capacidade = valor; }
    }
}
