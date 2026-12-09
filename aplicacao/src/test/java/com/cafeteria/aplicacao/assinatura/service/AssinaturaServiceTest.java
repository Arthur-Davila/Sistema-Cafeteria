package com.cafeteria.aplicacao.assinatura.service;

import com.cafeteria.aplicacao.assinatura.model.CotacaoAssinatura;
import com.cafeteria.aplicacao.assinatura.exception.IntegracaoPagamentoIndisponivelException;
import com.cafeteria.aplicacao.assinatura.port.AssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FaixaCepAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FeriadoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.GatewayPagamentoPort;
import com.cafeteria.aplicacao.assinatura.port.GraoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.NotificacaoAssinaturaPort;
import com.cafeteria.aplicacao.assinatura.port.PedidoRecorrenteRepository;
import com.cafeteria.aplicacao.assinatura.port.PlanoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.TentativaPagamentoRepository;
import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;
import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;
import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.MoagemCafe;
import com.cafeteria.assinatura.domain.model.NotificacaoAssinatura;
import com.cafeteria.assinatura.domain.model.PedidoRecorrente;
import com.cafeteria.assinatura.domain.model.PeriodicidadeAssinatura;
import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import com.cafeteria.assinatura.domain.model.TentativaPagamento;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssinaturaServiceTest {
    @Test
    void aplicaDescontoProgressivoEIsentaFreteMensalNaMesmaRegiao() {
        TestRepositories repos = new TestRepositories();
        repos.assinaturas.assinatura = assinaturaAtiva(
                new PlanoAssinatura(
                        "Mensal", PeriodicidadeAssinatura.MENSAL,
                        new BigDecimal("100.00"), new BigDecimal("12.00")),
                LocalDate.of(2026, 1, 10));
        repos.faixasCep.faixas.add(new FaixaCepAssinatura("00000000", "99999999", "CENTRO"));
        AssinaturaService service = service(repos, LocalDate.of(2026, 4, 10));

        CotacaoAssinatura cotacao = service.cotar(1L);

        assertEquals(5, cotacao.descontoProgressivoPercentual());
        assertEquals(new BigDecimal("95.00"), cotacao.valorPlanoComDesconto());
        assertEquals(new BigDecimal("0.00"), cotacao.valorFrete());
        assertEquals(new BigDecimal("95.00"), cotacao.valorTotal());
    }

    @Test
    void limitaDescontoProgressivoA20PorCento() {
        TestRepositories repos = new TestRepositories();
        repos.assinaturas.assinatura = assinaturaAtiva(
                new PlanoAssinatura(
                        "Anual", PeriodicidadeAssinatura.ANUAL,
                        new BigDecimal("100.00"), new BigDecimal("12.00")),
                LocalDate.of(2020, 1, 1));
        AssinaturaService service = service(repos, LocalDate.of(2026, 4, 10));

        CotacaoAssinatura cotacao = service.cotar(1L);

        assertEquals(20, cotacao.descontoProgressivoPercentual());
        assertEquals(new BigDecimal("80.00"), cotacao.valorPlanoComDesconto());
        assertEquals(new BigDecimal("0.00"), cotacao.valorFrete());
    }

    @Test
    void naoAcumulaDescontoEnquantoPrimeiroPagamentoEstaPendente() {
        TestRepositories repos = new TestRepositories();
        repos.assinaturas.assinatura = new Assinatura(
                "CLIENTE-1",
                new PlanoAssinatura(
                        "Mensal", PeriodicidadeAssinatura.MENSAL,
                        new BigDecimal("100.00"), new BigDecimal("12.00")),
                "01000-000",
                2L,
                TorraCafe.MEDIA,
                MoagemCafe.GRAO,
                LocalDate.of(2026, 1, 10));

        CotacaoAssinatura cotacao = service(repos, LocalDate.of(2026, 4, 10)).cotar(1L);

        assertEquals(0, cotacao.descontoProgressivoPercentual());
        assertEquals(new BigDecimal("100.00"), cotacao.valorPlanoComDesconto());
    }

    @Test
    void bloqueiaAlteracaoDePreferenciasDepoisDoPrazoDoCiclo() {
        TestRepositories repos = new TestRepositories();
        repos.assinaturas.assinatura = assinaturaAtiva(
                new PlanoAssinatura(
                        "Mensal", PeriodicidadeAssinatura.MENSAL,
                        new BigDecimal("100.00"), new BigDecimal("12.00")),
                LocalDate.of(2026, 3, 15));
        repos.graos.grao = new GraoAssinatura("Grao", TorraCafe.MEDIA, Set.of("chocolate"), 5);
        AssinaturaService service = service(repos, LocalDate.of(2026, 4, 11));

        assertThrows(IllegalStateException.class, () -> service.alterarPreferencias(
                1L, "01000-000", 2L, TorraCafe.MEDIA, MoagemCafe.FINA));
    }

    @Test
    void permiteAlterarPreferenciasExatamenteCincoDiasAntesDaCobranca() {
        TestRepositories repos = new TestRepositories();
        repos.assinaturas.assinatura = assinaturaAtiva(
                new PlanoAssinatura(
                        "Mensal", PeriodicidadeAssinatura.MENSAL,
                        new BigDecimal("100.00"), new BigDecimal("12.00")),
                LocalDate.of(2026, 3, 15));
        repos.graos.grao = new GraoAssinatura("Grao", TorraCafe.MEDIA, Set.of("chocolate"), 5);
        AssinaturaService service = service(repos, LocalDate.of(2026, 4, 10));

        Assinatura atualizada = service.alterarPreferencias(
                1L, "01000-000", 3L, TorraCafe.MEDIA, MoagemCafe.FINA);

        assertEquals(3L, atualizada.getGraoId());
    }

    @Test
    void naoProcessaCobrancasSemGatewayConfigurado() {
        AssinaturaService service = service(new TestRepositories(), LocalDate.of(2026, 4, 10));

        assertThrows(IntegracaoPagamentoIndisponivelException.class, service::processarCobrancas);
    }

    private static Assinatura assinaturaAtiva(PlanoAssinatura plano, LocalDate inicio) {
        Assinatura assinatura = new Assinatura(
                "CLIENTE-1", plano, "01000-000", 2L, TorraCafe.MEDIA, MoagemCafe.GRAO, inicio);
        assinatura.registrarPagamentoAprovado(inicio);
        return assinatura;
    }

    private static AssinaturaService service(TestRepositories repos, LocalDate hoje) {
        Clock clock = Clock.fixed(hoje.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new AssinaturaService(
                repos.planos,
                repos.assinaturas,
                repos.graos,
                repos.feriados,
                repos.faixasCep,
                repos.pedidos,
                repos.tentativas,
                repos.notificacoes,
                Optional.<GatewayPagamentoPort>empty(),
                clock,
                "CENTRO",
                "Sao Paulo");
    }

    private static final class TestRepositories {
        private final Planos planos = new Planos();
        private final Assinaturas assinaturas = new Assinaturas();
        private final Graos graos = new Graos();
        private final Feriados feriados = new Feriados();
        private final FaixasCep faixasCep = new FaixasCep();
        private final Pedidos pedidos = new Pedidos();
        private final Tentativas tentativas = new Tentativas();
        private final Notificacoes notificacoes = new Notificacoes();
    }

    private static final class Planos implements PlanoAssinaturaRepository {
        @Override public List<PlanoAssinatura> listar() { return List.of(); }
        @Override public Optional<PlanoAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public Optional<PlanoAssinatura> buscarPorNome(String nome) { return Optional.empty(); }
        @Override public PlanoAssinatura salvar(PlanoAssinatura plano) { return plano; }
    }

    private static final class Assinaturas implements AssinaturaRepository {
        private Assinatura assinatura;
        @Override public Optional<Assinatura> buscarPorId(Long id) { return Optional.ofNullable(assinatura); }
        @Override public boolean existeClienteComAssinaturaEmAndamento(String clienteId) { return false; }
        @Override public List<Assinatura> listar() { return List.of(); }
        @Override public List<Assinatura> buscarProcessaveis() { return List.of(); }
        @Override public List<Assinatura> buscarPausadas() { return List.of(); }
        @Override public Assinatura salvar(Assinatura valor) { assinatura = valor; return valor; }
    }

    private static final class Graos implements GraoAssinaturaRepository {
        private GraoAssinatura grao;
        @Override public Optional<GraoAssinatura> buscarPorId(Long id) { return Optional.ofNullable(grao); }
        @Override public List<GraoAssinatura> listar() { return grao == null ? List.of() : List.of(grao); }
        @Override public List<GraoAssinatura> buscarDisponiveisPorTorra(TorraCafe torra) {
            return listar().stream().filter(item -> item.getTorra() == torra && item.getEstoqueUnidades() > 0).toList();
        }
        @Override public GraoAssinatura salvar(GraoAssinatura valor) { grao = valor; return valor; }
        @Override public void excluir(Long id) {
            if (grao != null && Objects.equals(grao.getId(), id)) {
                grao = null;
            }
        }
    }

    private static final class Feriados implements FeriadoAssinaturaRepository {
        @Override public List<FeriadoAssinatura> listar() { return List.of(); }
        @Override public boolean existeNaData(LocalDate data) { return false; }
        @Override public Optional<FeriadoAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public FeriadoAssinatura salvar(FeriadoAssinatura feriado) { return feriado; }
        @Override public void excluir(Long id) { }
    }

    private static final class FaixasCep implements FaixaCepAssinaturaRepository {
        private final List<FaixaCepAssinatura> faixas = new ArrayList<>();
        @Override public List<FaixaCepAssinatura> listar() { return List.copyOf(faixas); }
        @Override public Optional<FaixaCepAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public FaixaCepAssinatura salvar(FaixaCepAssinatura faixa) { faixas.add(faixa); return faixa; }
        @Override public void excluir(Long id) { }
    }

    private static final class Pedidos implements PedidoRecorrenteRepository {
        @Override public boolean existeParaCiclo(Long assinaturaId, LocalDate dataFaturamento) { return false; }
        @Override public List<PedidoRecorrente> listarPorAssinatura(Long assinaturaId) { return List.of(); }
        @Override public PedidoRecorrente salvar(PedidoRecorrente pedido) { return pedido; }
    }

    private static final class Tentativas implements TentativaPagamentoRepository {
        @Override public List<TentativaPagamento> listarPorAssinatura(Long assinaturaId) { return List.of(); }
        @Override public TentativaPagamento salvar(TentativaPagamento tentativa) { return tentativa; }
    }

    private static final class Notificacoes implements NotificacaoAssinaturaPort {
        @Override public void enfileirar(Long assinaturaId, String clienteId, String mensagem, Instant criadaEm) { }
        @Override public List<NotificacaoAssinatura> listarPendentes() { return List.of(); }
        @Override public void marcarEnviada(Long notificacaoId) { }
    }
}
