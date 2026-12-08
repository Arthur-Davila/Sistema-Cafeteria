package com.cafeteria.aplicacao.compras.service;

import com.cafeteria.aplicacao.compras.evento.PublicadorOrdemCompraRecebida;
import com.cafeteria.aplicacao.compras.port.ConsultaContasAtrasadas;
import com.cafeteria.aplicacao.compras.port.FornecedorRepository;
import com.cafeteria.aplicacao.compras.port.OrdemCompraRepository;
import com.cafeteria.compras.domain.model.Fornecedor;
import com.cafeteria.compras.domain.model.FornecedorInaptoException;
import com.cafeteria.compras.domain.model.FornecedorNaoEncontradoException;
import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrdemCompraNaoEncontradaException;
import com.cafeteria.compras.domain.model.OrdemCompraRecebida;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.RecebimentoItem;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Casos de uso do F10 - Gestao de Compras de Insumos. */
@Service
public class OrdemCompraService {

    private final OrdemCompraRepository ordens;
    private final FornecedorRepository fornecedores;
    private final ConsultaContasAtrasadas contas;
    private final PublicadorOrdemCompraRecebida publicador;
    private final Clock clock;

    public OrdemCompraService(OrdemCompraRepository ordens, FornecedorRepository fornecedores,
                              ConsultaContasAtrasadas contas, PublicadorOrdemCompraRecebida publicador,
                              Clock clock) {
        this.ordens = Objects.requireNonNull(ordens, "ordens");
        this.fornecedores = Objects.requireNonNull(fornecedores, "fornecedores");
        this.contas = Objects.requireNonNull(contas, "contas");
        this.publicador = Objects.requireNonNull(publicador, "publicador");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** F10.1 - O gerente monta uma ordem (rascunho) para um fornecedor apto. */
    @Transactional
    public OrdemCompra criarRascunho(String fornecedorId, List<ItemOrdemCompraComando> itens, String criadaPor) {
        exigirFornecedorApto(fornecedorId);
        OrdemCompra ordem = OrdemCompra.criarRascunho(fornecedorId, OrigemOrdemCompra.MANUAL,
                paraDominio(itens), criadaPor, Instant.now(clock));
        ordens.salvar(ordem);
        return ordem;
    }

    /**
     * Ponto de integracao com o Estoque (F03 RN3 / F10.2): quando um insumo atinge o ponto de pedido,
     * o estoque chama este metodo e um rascunho automatico fica esperando a aprovacao do gerente.
     * Se ja houver rascunho automatico com o insumo, nao duplica.
     */
    @Transactional
    public Optional<OrdemCompra> gerarRascunhoAutomatico(String fornecedorId, String codigoInsumo,
                                                         String nomeInsumo, String unidadeMedida,
                                                         BigDecimal quantidadeSugerida) {
        obterFornecedor(fornecedorId);
        if (ordens.existeRascunhoAutomaticoComInsumo(codigoInsumo)) {
            return Optional.empty();
        }
        ItemOrdemCompraComando item = new ItemOrdemCompraComando(
                codigoInsumo, nomeInsumo, unidadeMedida, quantidadeSugerida, BigDecimal.ZERO);
        OrdemCompra ordem = OrdemCompra.criarRascunho(fornecedorId, OrigemOrdemCompra.AUTOMATICA,
                List.of(item.paraDominio()), "SISTEMA", Instant.now(clock));
        ordens.salvar(ordem);
        return Optional.of(ordem);
    }

    @Transactional
    public OrdemCompra adicionarItem(String ordemId, ItemOrdemCompraComando item) {
        OrdemCompra ordem = obter(ordemId);
        ordem.adicionarItem(item.paraDominio());
        ordens.salvar(ordem);
        return ordem;
    }

    @Transactional
    public OrdemCompra removerItem(String ordemId, String codigoInsumo) {
        OrdemCompra ordem = obter(ordemId);
        ordem.removerItem(codigoInsumo);
        ordens.salvar(ordem);
        return ordem;
    }

    /** F10.1, F10.2 e F10.3 - Emitir (ou aprovar o rascunho automatico). RN2 e conferida de novo aqui. */
    @Transactional
    public OrdemCompra emitir(String ordemId) {
        OrdemCompra ordem = obter(ordemId);
        exigirFornecedorApto(ordem.getFornecedorId());
        ordem.emitir(Instant.now(clock));
        ordens.salvar(ordem);
        return ordem;
    }

    /**
     * F10.4 / RN1 - Marca como recebida e avisa os observadores.
     * O {@code EntradaEstoqueObserver} cria os lotes no estoque. Tudo roda na mesma transacao:
     * se o estoque recusar um lote, o recebimento inteiro e desfeito.
     */
    @Transactional
    public OrdemCompra receber(String ordemId, List<RecebimentoItem> recebimentos, String recebidoPor) {
        OrdemCompra ordem = obter(ordemId);
        OrdemCompraRecebida evento = ordem.receber(
                recebimentos, recebidoPor, LocalDate.now(clock), Instant.now(clock));
        ordens.salvar(ordem);
        publicador.notificar(evento);
        return ordem;
    }

    @Transactional
    public OrdemCompra cancelar(String ordemId) {
        OrdemCompra ordem = obter(ordemId);
        ordem.cancelar();
        ordens.salvar(ordem);
        return ordem;
    }

    /** F10.5 */
    @Transactional(readOnly = true)
    public List<OrdemCompra> listar(StatusOrdemCompra status) {
        return ordens.listar(status);
    }

    @Transactional(readOnly = true)
    public OrdemCompra obter(String ordemId) {
        return ordens.buscarPorId(ordemId).orElseThrow(() -> new OrdemCompraNaoEncontradaException(ordemId));
    }

    /** F10 RN2 - Fornecedor ativo e sem conta a pagar atrasada (F09 RN2). */
    private void exigirFornecedorApto(String fornecedorId) {
        Fornecedor fornecedor = obterFornecedor(fornecedorId);
        if (!fornecedor.isAtivo()) {
            throw new FornecedorInaptoException(
                    "fornecedor " + fornecedor.getRazaoSocial() + " esta inativo");
        }
        if (contas.possuiContaAtrasada(fornecedor.getId())) {
            throw new FornecedorInaptoException(
                    "fornecedor " + fornecedor.getRazaoSocial() + " tem conta a pagar atrasada");
        }
    }

    private Fornecedor obterFornecedor(String fornecedorId) {
        if (fornecedorId == null || fornecedorId.isBlank()) {
            throw new IllegalArgumentException("fornecedor e obrigatorio");
        }
        return fornecedores.buscarPorId(fornecedorId)
                .orElseThrow(() -> new FornecedorNaoEncontradoException(fornecedorId));
    }

    private static List<com.cafeteria.compras.domain.model.ItemOrdemCompra> paraDominio(
            List<ItemOrdemCompraComando> itens) {
        return itens == null ? List.of() : itens.stream().map(ItemOrdemCompraComando::paraDominio).toList();
    }
}
