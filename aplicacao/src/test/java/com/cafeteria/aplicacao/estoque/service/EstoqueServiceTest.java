package com.cafeteria.aplicacao.estoque.service;

import com.cafeteria.aplicacao.estoque.model.AlertaValidade;
import com.cafeteria.aplicacao.estoque.model.RelatorioRecall;
import com.cafeteria.estoque.domain.repository.LoteEstoqueRepository;
import com.cafeteria.estoque.domain.model.ConsumoLote;
import com.cafeteria.estoque.domain.model.EstoqueInsuficienteException;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import com.cafeteria.estoque.domain.model.MovimentacaoLote;
import com.cafeteria.estoque.domain.model.TipoMovimentacaoLote;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstoqueServiceTest {
    private static final LocalDate HOJE = LocalDate.of(2026, 11, 30);

    private InMemoryLoteRepository repository;
    private EstoqueService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLoteRepository();
        Clock clock = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);
        service = new EstoqueService(repository, clock);
    }

    @Test
    void consomePrimeiroLoteValidoERegistraPedidoClienteEFornecedor() {
        receber("LOTE-A", "FORN-A", "2", HOJE.plusDays(2));
        receber("LOTE-B", "FORN-B", "4", HOJE.plusDays(5));
        receber("LOTE-VENCIDO", "FORN-C", "10", HOJE.minusDays(1));

        List<ConsumoLote> consumos = service.consumir(
                "CAFE", new BigDecimal("4"), "PED-42", "CLI-8", "FUNC-1");

        assertEquals(List.of("LOTE-A", "LOTE-B"), codigosConsumo(consumos));
        assertEquals(new BigDecimal("2"), consumos.get(0).quantidade());
        assertEquals("FORN-A", consumos.get(0).fornecedorId());

        List<MovimentacaoLote> historico = service.historico("LOTE-A");
        MovimentacaoLote consumo = historico.stream()
                .filter(movimento -> movimento.tipo() == TipoMovimentacaoLote.CONSUMO)
                .findFirst()
                .orElseThrow();
        assertEquals("PED-42", consumo.pedidoId());
        assertEquals("CLI-8", consumo.clienteId());
        assertEquals("FUNC-1", consumo.responsavelId());

        RelatorioRecall recall = service.consultarRecall("LOTE-A");
        assertEquals("FORN-A", recall.fornecedorId());
        assertEquals(1, recall.consumos().size());
        assertEquals("PED-42", recall.consumos().get(0).pedidoId());
    }

    @Test
    void torragemAberturaPerdaEDescarteFicamNoHistorico() {
        receber("LOTE-A", "FORN-A", "2", HOJE.plusDays(2));

        service.registrarTorragem("LOTE-A", HOJE, "FUNC-2");
        service.registrarAbertura("LOTE-A", "FUNC-2");
        service.registrarPerda("LOTE-A", new BigDecimal("0.5"), "FUNC-2", "Derramado");
        service.descartar("LOTE-A", new BigDecimal("0.25"), "FUNC-2", "Avariado");

        LoteEstoque lote = repository.buscarPorCodigo("LOTE-A").orElseThrow();
        assertEquals(new BigDecimal("1.25"), lote.getQuantidadeDisponivel());
        assertEquals(List.of(
                        TipoMovimentacaoLote.RECEBIMENTO,
                        TipoMovimentacaoLote.TORRAGEM,
                        TipoMovimentacaoLote.ABERTURA,
                        TipoMovimentacaoLote.PERDA,
                        TipoMovimentacaoLote.DESCARTE),
                tiposMovimentacao(lote.getHistorico()));
    }

    @Test
    void consumoInsuficienteNaoAlteraNenhumLote() {
        receber("LOTE-A", "FORN-A", "2", HOJE.plusDays(2));

        assertThrows(EstoqueInsuficienteException.class, () -> service.consumir(
                "CAFE", new BigDecimal("3"), "PED-42", "CLI-8", "FUNC-1"));

        LoteEstoque lote = repository.buscarPorCodigo("LOTE-A").orElseThrow();
        assertEquals(new BigDecimal("2"), lote.getQuantidadeDisponivel());
        assertEquals(1, lote.getHistorico().size());
    }

    @Test
    void alertaListaSomenteLotesDentroDoPrazoSolicitado() {
        receber("LOTE-HOJE", "FORN-A", "2", HOJE);
        receber("LOTE-LOGO", "FORN-A", "2", HOJE.plusDays(3));
        receber("LOTE-LONGE", "FORN-A", "2", HOJE.plusDays(8));
        receber("LOTE-VENCIDO", "FORN-A", "2", HOJE.minusDays(1));

        List<AlertaValidade> alertas = service.alertasValidade(7);

        assertEquals(List.of("LOTE-HOJE", "LOTE-LOGO"), codigosAlerta(alertas));
        assertEquals(0, alertas.get(0).diasAteVencer());
    }

    @Test
    void editarMovimentacaoDePerdaAjustaSaldoDoLote() {
        receber("LOTE-A", "FORN-A", "10", HOJE.plusDays(5));
        service.registrarPerda("LOTE-A", new BigDecimal("2"), "FUNC-2", "Quebra");

        MovimentacaoLote perda = service.historico("LOTE-A").stream()
                .filter(movimento -> movimento.tipo() == TipoMovimentacaoLote.PERDA)
                .findFirst()
                .orElseThrow();

        service.editarMovimentacao(
                "LOTE-A",
                perda.id(),
                new BigDecimal("3"),
                null,
                "FUNC-3",
                "Quebra corrigida");

        LoteEstoque lote = repository.buscarPorCodigo("LOTE-A").orElseThrow();
        assertEquals(new BigDecimal("7"), lote.getQuantidadeDisponivel());

        MovimentacaoLote atualizada = service.historico("LOTE-A").stream()
                .filter(movimento -> movimento.id().equals(perda.id()))
                .findFirst()
                .orElseThrow();
        assertEquals(new BigDecimal("3"), atualizada.quantidade());
        assertEquals("FUNC-3", atualizada.responsavelId());
    }

    @Test
    void removerMovimentacaoDeDescarteDevolveQuantidadeAoLote() {
        receber("LOTE-A", "FORN-A", "10", HOJE.plusDays(5));
        service.descartar("LOTE-A", new BigDecimal("4"), "FUNC-2", "Produto impróprio");

        MovimentacaoLote descarte = service.historico("LOTE-A").stream()
                .filter(movimento -> movimento.tipo() == TipoMovimentacaoLote.DESCARTE)
                .findFirst()
                .orElseThrow();

        service.removerMovimentacao("LOTE-A", descarte.id());

        LoteEstoque lote = repository.buscarPorCodigo("LOTE-A").orElseThrow();
        assertEquals(new BigDecimal("10"), lote.getQuantidadeDisponivel());
        assertEquals(1, lote.getHistorico().size());
    }

    private void receber(String codigoLote, String fornecedorId, String quantidade, LocalDate validade) {
        service.receberLote(
                codigoLote,
                "CAFE",
                "Cafe",
                UnidadeMedida.QUILOGRAMA,
                new BigDecimal(quantidade),
                HOJE.minusDays(1),
                validade,
                null,
                fornecedorId,
                "FUNC-RECEBIMENTO");
    }

    private static List<String> codigosConsumo(List<ConsumoLote> consumos) {
        List<String> codigos = new ArrayList<>();
        for (ConsumoLote consumo : consumos) {
            codigos.add(consumo.codigoLote());
        }
        return codigos;
    }

    private static List<String> codigosAlerta(List<AlertaValidade> alertas) {
        List<String> codigos = new ArrayList<>();
        for (AlertaValidade alerta : alertas) {
            codigos.add(alerta.codigoLote());
        }
        return codigos;
    }

    private static List<TipoMovimentacaoLote> tiposMovimentacao(List<MovimentacaoLote> movimentos) {
        List<TipoMovimentacaoLote> tipos = new ArrayList<>();
        for (MovimentacaoLote movimento : movimentos) {
            tipos.add(movimento.tipo());
        }
        return tipos;
    }

    private static int compararFefo(LoteEstoque primeiro, LoteEstoque segundo) {
        int porValidade = primeiro.getDataValidade().compareTo(segundo.getDataValidade());
        if (porValidade != 0) {
            return porValidade;
        }
        int porEntrada = primeiro.getDataEntrada().compareTo(segundo.getDataEntrada());
        return porEntrada != 0 ? porEntrada : primeiro.getCodigoLote().compareTo(segundo.getCodigoLote());
    }

    private static final class InMemoryLoteRepository implements LoteEstoqueRepository {
        private final Map<String, LoteEstoque> lotes = new HashMap<>();

        @Override
        public boolean existePorCodigo(String codigoLote) {
            return lotes.containsKey(codigoLote);
        }

        @Override
        public Optional<LoteEstoque> buscarPorCodigo(String codigoLote) {
            return Optional.ofNullable(lotes.get(codigoLote));
        }

        @Override
        public List<LoteEstoque> buscarPorCodigoInsumo(String codigoInsumo) {
            return lotes.values().stream()
                    .filter(lote -> lote.getInsumo().getCodigo().equals(codigoInsumo))
                    .toList();
        }

        @Override
        public List<LoteEstoque> buscarDisponiveisParaConsumo(String codigoInsumo, LocalDate hoje) {
            List<LoteEstoque> disponiveis = lotes.values().stream()
                    .filter(lote -> lote.getInsumo().getCodigo().equals(codigoInsumo))
                    .filter(lote -> lote.getQuantidadeDisponivel().signum() > 0)
                    .filter(lote -> !lote.getDataValidade().isBefore(hoje))
                    .toList();
            List<LoteEstoque> ordenados = new ArrayList<>(disponiveis);
            ordenados.sort(EstoqueServiceTest::compararFefo);
            return ordenados;
        }

        @Override
        public List<LoteEstoque> buscarProximosDoVencimento(LocalDate hoje, LocalDate limite) {
            List<LoteEstoque> proximos = lotes.values().stream()
                    .filter(lote -> lote.getQuantidadeDisponivel().signum() > 0)
                    .filter(lote -> !lote.getDataValidade().isBefore(hoje))
                    .filter(lote -> !lote.getDataValidade().isAfter(limite))
                    .toList();
            List<LoteEstoque> ordenados = new ArrayList<>(proximos);
            ordenados.sort((primeiro, segundo) ->
                    primeiro.getDataValidade().compareTo(segundo.getDataValidade()));
            return ordenados;
        }

        @Override
        public void salvar(LoteEstoque lote) {
            lotes.put(lote.getCodigoLote(), lote);
        }
    }
}
