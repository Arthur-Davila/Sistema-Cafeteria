package com.cafeteria.compras.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * F10 - Gestao de Compras de Insumos. Agregado raiz da ordem de compra.
 *
 * <ul>
 *   <li>RN1 Ao ser recebida, a ordem gera o evento {@link OrdemCompraRecebida}, que da entrada
 *       no estoque criando um lote por item, com a validade da nota fiscal.</li>
 *   <li>RN2 So fornecedor ativo e sem conta atrasada: verificada no caso de uso,
 *       porque depende de outros agregados.</li>
 * </ul>
 */
public class OrdemCompra {

    private final String id;
    private final String fornecedorId;
    private final OrigemOrdemCompra origem;
    private final List<ItemOrdemCompra> itens;
    private StatusOrdemCompra status;
    private final String criadaPor;
    private final Instant criadaEm;
    private Instant emitidaEm;
    private Instant recebidaEm;
    private String recebidaPor;

    private OrdemCompra(String id, String fornecedorId, OrigemOrdemCompra origem,
                        List<ItemOrdemCompra> itens, StatusOrdemCompra status, String criadaPor,
                        Instant criadaEm, Instant emitidaEm, Instant recebidaEm, String recebidaPor) {
        this.id = exigirTexto(id, "id");
        this.fornecedorId = exigirTexto(fornecedorId, "fornecedor");
        this.origem = Objects.requireNonNull(origem, "origem");
        this.itens = new ArrayList<>(itens == null ? List.of() : itens);
        this.status = Objects.requireNonNull(status, "status");
        this.criadaPor = exigirTexto(criadaPor, "criada por");
        this.criadaEm = Objects.requireNonNull(criadaEm, "criada em");
        this.emitidaEm = emitidaEm;
        this.recebidaEm = recebidaEm;
        this.recebidaPor = recebidaPor;
    }

    public static OrdemCompra criarRascunho(String fornecedorId, OrigemOrdemCompra origem,
                                            List<ItemOrdemCompra> itens, String criadaPor,
                                            Instant agora) {
        OrdemCompra ordem = new OrdemCompra(UUID.randomUUID().toString(), fornecedorId, origem,
                List.of(), StatusOrdemCompra.RASCUNHO, criadaPor, agora, null, null, null);
        if (itens != null) {
            itens.forEach(ordem::adicionarItem);
        }
        return ordem;
    }

    public static OrdemCompra restaurar(String id, String fornecedorId, OrigemOrdemCompra origem,
                                        List<ItemOrdemCompra> itens, StatusOrdemCompra status,
                                        String criadaPor, Instant criadaEm, Instant emitidaEm,
                                        Instant recebidaEm, String recebidaPor) {
        return new OrdemCompra(id, fornecedorId, origem, itens, status, criadaPor,
                criadaEm, emitidaEm, recebidaEm, recebidaPor);
    }

    /** So o rascunho pode ser alterado. Um insumo aparece uma unica vez por ordem. */
    public void adicionarItem(ItemOrdemCompra item) {
        exigirStatus(StatusOrdemCompra.RASCUNHO, "alterar itens");
        Objects.requireNonNull(item, "item");
        boolean repetido = itens.stream()
                .anyMatch(existente -> existente.getCodigoInsumo().equals(item.getCodigoInsumo()));
        if (repetido) {
            throw new IllegalArgumentException(
                    "o insumo " + item.getCodigoInsumo() + " ja esta na ordem; ajuste a quantidade");
        }
        itens.add(item);
    }

    public void removerItem(String codigoInsumo) {
        exigirStatus(StatusOrdemCompra.RASCUNHO, "alterar itens");
        boolean removeu = itens.removeIf(item -> item.getCodigoInsumo().equals(codigoInsumo));
        if (!removeu) {
            throw new IllegalArgumentException("insumo " + codigoInsumo + " nao esta na ordem");
        }
    }

    /** F10.1 - RASCUNHO -> EMITIDA. Precisa de pelo menos um item. */
    public void emitir(Instant agora) {
        exigirStatus(StatusOrdemCompra.RASCUNHO, "emitir");
        if (itens.isEmpty()) {
            throw new IllegalStateException("ordem de compra sem itens nao pode ser emitida");
        }
        this.status = StatusOrdemCompra.EMITIDA;
        this.emitidaEm = Objects.requireNonNull(agora, "agora");
    }

    /**
     * F10.4 / RN1 - EMITIDA -> RECEBIDA. Todo item precisa da validade informada na nota,
     * e a validade nao pode estar vencida. Devolve o evento que vai dar entrada no estoque.
     */
    public OrdemCompraRecebida receber(List<RecebimentoItem> recebimentos, String recebidoPor,
                                       LocalDate hoje, Instant agora) {
        exigirStatus(StatusOrdemCompra.EMITIDA, "receber");
        String responsavel = exigirTexto(recebidoPor, "recebido por");
        Objects.requireNonNull(hoje, "hoje");
        Map<String, RecebimentoItem> porInsumo = new HashMap<>();
        for (RecebimentoItem recebimento : recebimentos == null ? List.<RecebimentoItem>of() : recebimentos) {
            porInsumo.put(recebimento.codigoInsumo(), recebimento);
        }

        Set<String> lotesUsados = new HashSet<>();
        List<OrdemCompraRecebida.ItemRecebido> recebidos = new ArrayList<>();
        int sequencia = 1;
        for (ItemOrdemCompra item : itens) {
            RecebimentoItem dados = porInsumo.get(item.getCodigoInsumo());
            if (dados == null || dados.dataValidade() == null) {
                throw new IllegalArgumentException(
                        "informe a validade do lote do insumo " + item.getNomeInsumo());
            }
            if (dados.dataValidade().isBefore(hoje)) {
                throw new IllegalArgumentException(
                        "o lote do insumo " + item.getNomeInsumo() + " chegou vencido");
            }
            String codigoLote = dados.codigoLote() == null || dados.codigoLote().isBlank()
                    ? gerarCodigoLote(sequencia)
                    : dados.codigoLote().trim();
            if (!lotesUsados.add(codigoLote)) {
                throw new IllegalArgumentException("codigo de lote repetido na ordem: " + codigoLote);
            }
            item.registrarRecebimento(codigoLote, dados.dataValidade());
            recebidos.add(new OrdemCompraRecebida.ItemRecebido(
                    item.getCodigoInsumo(), item.getNomeInsumo(), item.getUnidadeMedida(),
                    item.getQuantidade(), codigoLote, dados.dataValidade()));
            sequencia++;
        }

        this.status = StatusOrdemCompra.RECEBIDA;
        this.recebidaEm = Objects.requireNonNull(agora, "agora");
        this.recebidaPor = responsavel;
        return new OrdemCompraRecebida(id, fornecedorId, responsavel, hoje, recebidos);
    }

    /** Ordem ainda nao recebida pode ser cancelada. */
    public void cancelar() {
        if (status != StatusOrdemCompra.RASCUNHO && status != StatusOrdemCompra.EMITIDA) {
            throw new IllegalStateException("ordem " + status + " nao pode ser cancelada");
        }
        this.status = StatusOrdemCompra.CANCELADA;
    }

    public BigDecimal getValorTotal() {
        return itens.stream().map(ItemOrdemCompra::getValorTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String gerarCodigoLote(int sequencia) {
        return "OC-" + id.substring(0, 8).toUpperCase() + "-" + sequencia;
    }

    private void exigirStatus(StatusOrdemCompra esperado, String acao) {
        if (status != esperado) {
            throw new IllegalStateException(
                    "nao e possivel " + acao + ": a ordem esta " + status + " (precisa estar " + esperado + ")");
        }
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    public String getId() {
        return id;
    }

    public String getFornecedorId() {
        return fornecedorId;
    }

    public OrigemOrdemCompra getOrigem() {
        return origem;
    }

    public List<ItemOrdemCompra> getItens() {
        return List.copyOf(itens);
    }

    public StatusOrdemCompra getStatus() {
        return status;
    }

    public String getCriadaPor() {
        return criadaPor;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public Instant getEmitidaEm() {
        return emitidaEm;
    }

    public Instant getRecebidaEm() {
        return recebidaEm;
    }

    public String getRecebidaPor() {
        return recebidaPor;
    }
}
