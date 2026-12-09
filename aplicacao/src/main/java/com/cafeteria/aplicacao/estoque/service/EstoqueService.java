package com.cafeteria.aplicacao.estoque.service;

import com.cafeteria.aplicacao.estoque.model.AlertaValidade;
import com.cafeteria.aplicacao.estoque.model.RelatorioRecall;
import com.cafeteria.estoque.domain.repository.LoteEstoqueRepository;
import com.cafeteria.estoque.domain.model.ConsumoLote;
import com.cafeteria.estoque.domain.model.EstoqueInsuficienteException;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.LoteDuplicadoException;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import com.cafeteria.estoque.domain.model.LoteNaoEncontradoException;
import com.cafeteria.estoque.domain.model.MovimentacaoLote;
import com.cafeteria.estoque.domain.model.TipoMovimentacaoLote;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

@Service
public class EstoqueService {
    private final LoteEstoqueRepository lotes;
    private final Clock clock;

    public EstoqueService(LoteEstoqueRepository lotes, Clock clock) {
        this.lotes = Objects.requireNonNull(lotes, "lotes");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Transactional
    public LoteEstoque receberLote(
            String codigoLote,
            String codigoInsumo,
            String nomeInsumo,
            UnidadeMedida unidadeMedida,
            BigDecimal quantidade,
            LocalDate dataEntrada,
            LocalDate dataValidade,
            LocalDate dataTorra,
            String fornecedorId,
            String recebidoPor) {
        String codigoValido = exigirTexto(codigoLote, "codigoLote");
        String fornecedorValido = exigirTexto(fornecedorId, "fornecedorId");
        String responsavelValido = exigirTexto(recebidoPor, "recebidoPor");
        Insumo insumo = new Insumo(codigoInsumo, nomeInsumo, unidadeMedida);
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new IllegalArgumentException("quantidade deve ser maior que zero");
        }
        LoteEstoque lote = LoteEstoque.receber(
                codigoValido, insumo, quantidade, dataEntrada, dataValidade, dataTorra,
                fornecedorValido, responsavelValido, Instant.now(clock));
        if (lotes.existePorCodigo(codigoValido)) {
            throw new LoteDuplicadoException(codigoValido);
        }
        boolean dadosIncompativeis = lotes.buscarPorCodigoInsumo(insumo.getCodigo()).stream()
                .anyMatch(loteExistente -> !loteExistente.getInsumo().getNome().equals(insumo.getNome())
                        || loteExistente.getInsumo().getUnidadeMedida() != insumo.getUnidadeMedida());
        if (dadosIncompativeis) {
            throw new IllegalArgumentException(
                    "Nome e unidade de medida devem ser iguais para todos os lotes do mesmo insumo");
        }
        lotes.salvar(lote);
        return lote;
    }

    @Transactional
    public List<ConsumoLote> consumir(
            String codigoInsumo,
            BigDecimal quantidade,
            String pedidoId,
            String clienteId,
            String responsavelId) {
        String codigoValido = exigirTexto(codigoInsumo, "codigoInsumo");
        exigirTexto(pedidoId, "pedidoId");
        exigirTexto(clienteId, "clienteId");
        exigirTexto(responsavelId, "responsavelId");
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new IllegalArgumentException("quantidade deve ser maior que zero");
        }
        LocalDate hoje = LocalDate.now(clock);
        List<LoteEstoque> candidatos = new ArrayList<>(
                lotes.buscarDisponiveisParaConsumo(codigoValido, hoje));
        candidatos.sort(EstoqueService::compararFefo);
        BigDecimal totalDisponivel = BigDecimal.ZERO;
        for (LoteEstoque lote : candidatos) {
            totalDisponivel = totalDisponivel.add(lote.getQuantidadeDisponivel());
        }
        if (totalDisponivel.compareTo(quantidade) < 0) {
            throw new EstoqueInsuficienteException(
                    "Estoque valido insuficiente para o insumo " + codigoInsumo);
        }

        BigDecimal restante = quantidade;
        Instant agora = Instant.now(clock);
        List<ConsumoLote> consumos = new ArrayList<>();
        for (LoteEstoque lote : candidatos) {
            if (restante.signum() == 0) {
                break;
            }
            BigDecimal retirado = restante.min(lote.getQuantidadeDisponivel());
            consumos.add(lote.consumir(
                    retirado, hoje, pedidoId, clienteId, responsavelId, agora));
            lotes.salvar(lote);
            restante = restante.subtract(retirado);
        }
        return List.copyOf(consumos);
    }

    @Transactional(readOnly = true)
    public List<AlertaValidade> alertasValidade(int dias) {
        if (dias < 0) {
            throw new IllegalArgumentException("dias nao pode ser negativo");
        }
        LocalDate hoje = LocalDate.now(clock);
        LocalDate limite = hoje.plusDays(dias);
        return lotes.buscarProximosDoVencimento(hoje, limite).stream()
                .filter(lote -> lote.getQuantidadeDisponivel().signum() > 0)
                .map(lote -> new AlertaValidade(
                        lote.getCodigoLote(),
                        lote.getInsumo().getCodigo(),
                        lote.getInsumo().getNome(),
                        lote.getQuantidadeDisponivel(),
                        lote.getInsumo().getUnidadeMedida(),
                        lote.getDataValidade(),
                        ChronoUnit.DAYS.between(hoje, lote.getDataValidade()),
                        lote.getFornecedorId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoLote> historico(String codigoLote) {
        return obterLote(codigoLote).getHistorico();
    }

    @Transactional(readOnly = true)
    public RelatorioRecall consultarRecall(String codigoLote) {
        LoteEstoque lote = obterLote(codigoLote);
        List<MovimentacaoLote> consumos = lote.getHistorico().stream()
                .filter(movimento -> movimento.tipo() == TipoMovimentacaoLote.CONSUMO)
                .toList();
        return new RelatorioRecall(
                lote.getCodigoLote(),
                lote.getInsumo().getCodigo(),
                lote.getInsumo().getNome(),
                lote.getFornecedorId(),
                consumos);
    }

    @Transactional
    public void registrarTorragem(String codigoLote, LocalDate dataTorra, String responsavelId) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.registrarTorragem(dataTorra, responsavelId, Instant.now(clock));
        lotes.salvar(lote);
    }

    @Transactional
    public void registrarAbertura(String codigoLote, String responsavelId) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.registrarAbertura(responsavelId, Instant.now(clock));
        lotes.salvar(lote);
    }

    @Transactional
    public void registrarPerda(
            String codigoLote, BigDecimal quantidade, String responsavelId, String observacao) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.registrarPerda(quantidade, responsavelId, observacao, Instant.now(clock));
        lotes.salvar(lote);
    }

    @Transactional
    public void descartar(
            String codigoLote, BigDecimal quantidade, String responsavelId, String observacao) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.descartar(quantidade, responsavelId, observacao, Instant.now(clock));
        lotes.salvar(lote);
    }

    @Transactional
    public void editarMovimentacao(
            String codigoLote,
            UUID movimentacaoId,
            BigDecimal quantidade,
            LocalDate dataTorra,
            String responsavelId,
            String observacao) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.editarMovimentacao(
                movimentacaoId, quantidade, dataTorra, responsavelId, observacao, Instant.now(clock));
        lotes.salvar(lote);
    }

    @Transactional
    public void removerMovimentacao(String codigoLote, UUID movimentacaoId) {
        LoteEstoque lote = obterLote(codigoLote);
        lote.removerMovimentacao(movimentacaoId);
        lotes.salvar(lote);
    }

    private LoteEstoque obterLote(String codigoLote) {
        exigirTexto(codigoLote, "codigoLote");
        return lotes.buscarPorCodigo(codigoLote)
                .orElseThrow(() -> new LoteNaoEncontradoException(codigoLote));
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    private static int compararFefo(LoteEstoque primeiro, LoteEstoque segundo) {
        int porValidade = primeiro.getDataValidade().compareTo(segundo.getDataValidade());
        if (porValidade != 0) {
            return porValidade;
        }
        int porEntrada = primeiro.getDataEntrada().compareTo(segundo.getDataEntrada());
        return porEntrada != 0 ? porEntrada : primeiro.getCodigoLote().compareTo(segundo.getCodigoLote());
    }
}
