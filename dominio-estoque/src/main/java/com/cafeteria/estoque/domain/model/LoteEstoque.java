package com.cafeteria.estoque.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoteEstoque {
    private final String codigoLote;
    private final Insumo insumo;
    private final BigDecimal quantidadeRecebida;
    private BigDecimal quantidadeDisponivel;
    private final LocalDate dataEntrada;
    private final LocalDate dataValidade;
    private LocalDate dataTorra;
    private final String fornecedorId;
    private final List<MovimentacaoLote> historico;

    private LoteEstoque(
            String codigoLote,
            Insumo insumo,
            BigDecimal quantidadeRecebida,
            BigDecimal quantidadeDisponivel,
            LocalDate dataEntrada,
            LocalDate dataValidade,
            LocalDate dataTorra,
            String fornecedorId,
            List<MovimentacaoLote> historico) {
        this.codigoLote = Insumo.exigirTexto(codigoLote, "codigoLote");
        this.insumo = exigirNaoNulo(insumo, "insumo");
        this.quantidadeRecebida = exigirQuantidadePositiva(quantidadeRecebida, "quantidadeRecebida");
        this.quantidadeDisponivel = exigirQuantidadeNaoNegativa(quantidadeDisponivel);
        this.dataEntrada = exigirNaoNulo(dataEntrada, "dataEntrada");
        this.dataValidade = exigirNaoNulo(dataValidade, "dataValidade");
        this.dataTorra = dataTorra;
        this.fornecedorId = Insumo.exigirTexto(fornecedorId, "fornecedorId");
        this.historico = new ArrayList<>(exigirNaoNulo(historico, "historico"));
        if (this.quantidadeDisponivel.compareTo(this.quantidadeRecebida) > 0) {
            throw new IllegalArgumentException("Quantidade disponivel excede a quantidade recebida");
        }
    }

    public static LoteEstoque receber(
            String codigoLote,
            Insumo insumo,
            BigDecimal quantidade,
            LocalDate dataEntrada,
            LocalDate dataValidade,
            LocalDate dataTorra,
            String fornecedorId,
            String recebidoPor,
            Instant ocorridoEm) {
        LoteEstoque lote = new LoteEstoque(
                codigoLote, insumo, quantidade, quantidade, dataEntrada, dataValidade,
                dataTorra, fornecedorId, List.of());
        lote.adicionarMovimentacao(
                TipoMovimentacaoLote.RECEBIMENTO, quantidade, ocorridoEm, recebidoPor, null, null, null);
        if (dataTorra != null) {
            lote.adicionarMovimentacao(
                    TipoMovimentacaoLote.TORRAGEM, BigDecimal.ZERO, ocorridoEm,
                    recebidoPor, null, null, dataTorra.toString());
        }
        return lote;
    }

    public static LoteEstoque restaurar(
            String codigoLote,
            Insumo insumo,
            BigDecimal quantidadeRecebida,
            BigDecimal quantidadeDisponivel,
            LocalDate dataEntrada,
            LocalDate dataValidade,
            LocalDate dataTorra,
            String fornecedorId,
            List<MovimentacaoLote> historico) {
        return new LoteEstoque(
                codigoLote, insumo, quantidadeRecebida, quantidadeDisponivel,
                dataEntrada, dataValidade, dataTorra, fornecedorId, historico);
    }

    public ConsumoLote consumir(
            BigDecimal quantidade,
            LocalDate hoje,
            String pedidoId,
            String clienteId,
            String responsavelId,
            Instant ocorridoEm) {
        BigDecimal valor = exigirQuantidadePositiva(quantidade, "quantidade");
        LocalDate dataAtual = exigirNaoNulo(hoje, "hoje");
        String pedido = Insumo.exigirTexto(pedidoId, "pedidoId");
        String cliente = Insumo.exigirTexto(clienteId, "clienteId");
        String responsavel = Insumo.exigirTexto(responsavelId, "responsavelId");
        Instant instante = exigirNaoNulo(ocorridoEm, "ocorridoEm");
        if (dataValidade.isBefore(dataAtual)) {
            throw new IllegalStateException("Lote vencido nao pode ser consumido: " + codigoLote);
        }
        if (quantidadeDisponivel.compareTo(valor) < 0) {
            throw new EstoqueInsuficienteException("Quantidade insuficiente no lote " + codigoLote);
        }
        quantidadeDisponivel = quantidadeDisponivel.subtract(valor);
        adicionarMovimentacao(
                TipoMovimentacaoLote.CONSUMO, valor, instante, responsavel, pedido, cliente, null);
        return new ConsumoLote(codigoLote, insumo.getCodigo(), fornecedorId, insumo.getUnidadeMedida(), valor);
    }

    public void registrarPerda(BigDecimal quantidade, String responsavelId, String observacao, Instant ocorridoEm) {
        reduzirSaldo(quantidade, TipoMovimentacaoLote.PERDA, responsavelId, observacao, ocorridoEm);
    }

    public void descartar(BigDecimal quantidade, String responsavelId, String observacao, Instant ocorridoEm) {
        reduzirSaldo(quantidade, TipoMovimentacaoLote.DESCARTE, responsavelId, observacao, ocorridoEm);
    }

    public void registrarTorragem(LocalDate data, String responsavelId, Instant ocorridoEm) {
        LocalDate dataValida = exigirNaoNulo(data, "dataTorra");
        String responsavel = Insumo.exigirTexto(responsavelId, "responsavelId");
        Instant instante = exigirNaoNulo(ocorridoEm, "ocorridoEm");
        this.dataTorra = dataValida;
        adicionarMovimentacao(
                TipoMovimentacaoLote.TORRAGEM, BigDecimal.ZERO, instante,
                responsavel, null, null, dataValida.toString());
    }

    public void registrarAbertura(String responsavelId, Instant ocorridoEm) {
        adicionarMovimentacao(
                TipoMovimentacaoLote.ABERTURA, BigDecimal.ZERO, ocorridoEm,
                responsavelId, null, null, null);
    }

    public void editarMovimentacao(
            UUID movimentacaoId,
            BigDecimal quantidade,
            LocalDate dataTorra,
            String responsavelId,
            String observacao,
            Instant ocorridoEm) {
        MovimentacaoLote atual = historico.stream()
                .filter(movimento -> movimento.id().equals(movimentacaoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Movimentacao nao encontrada."));

        String responsavel = Insumo.exigirTexto(responsavelId, "responsavelId");
        Instant instante = exigirNaoNulo(ocorridoEm, "ocorridoEm");

        if (atual.tipo() == TipoMovimentacaoLote.PERDA
                || atual.tipo() == TipoMovimentacaoLote.DESCARTE
                || atual.tipo() == TipoMovimentacaoLote.CONSUMO) {
            BigDecimal novaQuantidade = exigirQuantidadePositiva(
                    quantidade, "quantidade");
            quantidadeDisponivel = quantidadeDisponivel.add(atual.quantidade());
            if (quantidadeDisponivel.compareTo(novaQuantidade) < 0) {
                quantidadeDisponivel = quantidadeDisponivel.subtract(atual.quantidade());
                throw new EstoqueInsuficienteException(
                        "Quantidade insuficiente no lote " + codigoLote);
            }
            quantidadeDisponivel = quantidadeDisponivel.subtract(novaQuantidade);
        }

        if (atual.tipo() == TipoMovimentacaoLote.TORRAGEM) {
            this.dataTorra = exigirNaoNulo(dataTorra, "dataTorra");
        }

        historico.remove(atual);
        historico.add(new MovimentacaoLote(
                atual.id(),
                atual.sequencia(),
                atual.tipo(),
                atual.tipo() == TipoMovimentacaoLote.PERDA
                        || atual.tipo() == TipoMovimentacaoLote.DESCARTE
                        || atual.tipo() == TipoMovimentacaoLote.CONSUMO
                    ? quantidade
                    : atual.quantidade(),
                instante,
                responsavel,
                atual.pedidoId(),
                atual.clienteId(),
                atual.tipo() == TipoMovimentacaoLote.TORRAGEM
                        ? dataTorra.toString()
                        : observacao));
    }

    public void removerMovimentacao(UUID movimentacaoId) {
        MovimentacaoLote atual = historico.stream()
                .filter(movimento -> movimento.id().equals(movimentacaoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Movimentacao nao encontrada."));

        if (atual.tipo() == TipoMovimentacaoLote.PERDA
                || atual.tipo() == TipoMovimentacaoLote.DESCARTE
                || atual.tipo() == TipoMovimentacaoLote.CONSUMO) {
            quantidadeDisponivel = quantidadeDisponivel.add(atual.quantidade());
        }
        if (atual.tipo() == TipoMovimentacaoLote.RECEBIMENTO) {
            throw new IllegalStateException(
                    "O recebimento deve ser alterado pelo registro do lote.");
        }
        historico.remove(atual);
    }

    private void reduzirSaldo(
            BigDecimal quantidade,
            TipoMovimentacaoLote tipo,
            String responsavelId,
            String observacao,
            Instant ocorridoEm) {
        BigDecimal valor = exigirQuantidadePositiva(quantidade, "quantidade");
        String responsavel = Insumo.exigirTexto(responsavelId, "responsavelId");
        Instant instante = exigirNaoNulo(ocorridoEm, "ocorridoEm");
        if (quantidadeDisponivel.compareTo(valor) < 0) {
            throw new EstoqueInsuficienteException("Quantidade insuficiente no lote " + codigoLote);
        }
        quantidadeDisponivel = quantidadeDisponivel.subtract(valor);
        adicionarMovimentacao(tipo, valor, instante, responsavel, null, null, observacao);
    }

    private void adicionarMovimentacao(
            TipoMovimentacaoLote tipo,
            BigDecimal quantidade,
            Instant ocorridoEm,
            String responsavelId,
            String pedidoId,
            String clienteId,
            String observacao) {
        long sequencia = 1;
        for (MovimentacaoLote movimento : historico) {
            sequencia = Math.max(sequencia, movimento.sequencia() + 1);
        }
        historico.add(new MovimentacaoLote(
                UUID.randomUUID(),
                sequencia,
                exigirNaoNulo(tipo, "tipo"),
                exigirNaoNulo(quantidade, "quantidade"),
                exigirNaoNulo(ocorridoEm, "ocorridoEm"),
                Insumo.exigirTexto(responsavelId, "responsavelId"),
                pedidoId,
                clienteId,
                observacao));
    }

    private static BigDecimal exigirQuantidadePositiva(BigDecimal quantidade, String campo) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new IllegalArgumentException(campo + " deve ser maior que zero");
        }
        if (quantidade.stripTrailingZeros().scale() > 4) {
            throw new IllegalArgumentException(campo + " aceita no maximo quatro casas decimais");
        }
        return quantidade;
    }

    private static BigDecimal exigirQuantidadeNaoNegativa(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() < 0) {
            throw new IllegalArgumentException("quantidadeDisponivel nao pode ser negativa");
        }
        return quantidade;
    }

    private static <T> T exigirNaoNulo(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " nao pode ser nulo");
        }
        return valor;
    }

    public String getCodigoLote() {
        return codigoLote;
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public BigDecimal getQuantidadeRecebida() {
        return quantidadeRecebida;
    }

    public BigDecimal getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public LocalDate getDataTorra() {
        return dataTorra;
    }

    public String getFornecedorId() {
        return fornecedorId;
    }

    public List<MovimentacaoLote> getHistorico() {
        return List.copyOf(historico);
    }
}
