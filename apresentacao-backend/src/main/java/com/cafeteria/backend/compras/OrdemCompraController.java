package com.cafeteria.backend.compras;

import com.cafeteria.aplicacao.compras.service.ItemOrdemCompraComando;
import com.cafeteria.aplicacao.compras.service.OrdemCompraService;
import com.cafeteria.compras.domain.model.ItemOrdemCompra;
import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.RecebimentoItem;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** F10 - Gestao de Compras de Insumos. */
@RestController
@RequestMapping("/api/compras/ordens")
public class OrdemCompraController {

    private final OrdemCompraService ordens;

    public OrdemCompraController(OrdemCompraService ordens) {
        this.ordens = ordens;
    }

    /** F10.5 - ?status=RASCUNHO|EMITIDA|RECEBIDA|CANCELADA (opcional). */
    @GetMapping
    public List<OrdemCompraResponse> listar(@RequestParam(name = "status", required = false) StatusOrdemCompra status) {
        return ordens.listar(status).stream().map(OrdemCompraResponse::de).toList();
    }

    @GetMapping("/{id}")
    public OrdemCompraResponse buscar(@PathVariable String id) {
        return OrdemCompraResponse.de(ordens.obter(id));
    }

    /** F10.1 - Cria o rascunho. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemCompraResponse criar(@RequestHeader("X-Matricula") String matricula,
                                     @RequestBody CriarOrdemRequest request) {
        return OrdemCompraResponse.de(ordens.criarRascunho(request.fornecedorId(), request.itens(), matricula));
    }

    /** F10.2 - Usado pelo Estoque (F03 RN3) para pedir reposicao de um insumo. */
    @PostMapping("/rascunho-automatico")
    public OrdemCompraResponse rascunhoAutomatico(@RequestBody RascunhoAutomaticoRequest request) {
        return ordens.gerarRascunhoAutomatico(request.fornecedorId(), request.codigoInsumo(),
                        request.nomeInsumo(), request.unidadeMedida(), request.quantidade())
                .map(OrdemCompraResponse::de)
                .orElse(null);
    }

    @PostMapping("/{id}/itens")
    public OrdemCompraResponse adicionarItem(@PathVariable String id, @RequestBody ItemOrdemCompraComando item) {
        return OrdemCompraResponse.de(ordens.adicionarItem(id, item));
    }

    @DeleteMapping("/{id}/itens/{codigoInsumo}")
    public OrdemCompraResponse removerItem(@PathVariable String id, @PathVariable String codigoInsumo) {
        return OrdemCompraResponse.de(ordens.removerItem(id, codigoInsumo));
    }

    /** F10.1 / F10.2 / F10.3 */
    @PostMapping("/{id}/emitir")
    public OrdemCompraResponse emitir(@PathVariable String id) {
        return OrdemCompraResponse.de(ordens.emitir(id));
    }

    /** F10.4 / RN1 - Recebe e da entrada no estoque. */
    @PostMapping("/{id}/receber")
    public OrdemCompraResponse receber(@PathVariable String id,
                                       @RequestHeader("X-Matricula") String matricula,
                                       @RequestBody List<RecebimentoItem> recebimentos) {
        return OrdemCompraResponse.de(ordens.receber(id, recebimentos, matricula));
    }

    @PostMapping("/{id}/cancelar")
    public OrdemCompraResponse cancelar(@PathVariable String id) {
        return OrdemCompraResponse.de(ordens.cancelar(id));
    }

    public record CriarOrdemRequest(String fornecedorId, List<ItemOrdemCompraComando> itens) {
    }

    public record RascunhoAutomaticoRequest(String fornecedorId, String codigoInsumo, String nomeInsumo,
                                            String unidadeMedida, BigDecimal quantidade) {
    }

    public record ItemResponse(String codigoInsumo, String nomeInsumo, String unidadeMedida,
                               BigDecimal quantidade, BigDecimal precoUnitario, BigDecimal valorTotal,
                               String codigoLote, LocalDate dataValidade) {
        static ItemResponse de(ItemOrdemCompra i) {
            return new ItemResponse(i.getCodigoInsumo(), i.getNomeInsumo(), i.getUnidadeMedida(),
                    i.getQuantidade(), i.getPrecoUnitario(), i.getValorTotal(),
                    i.getCodigoLote(), i.getDataValidade());
        }
    }

    public record OrdemCompraResponse(String id, String fornecedorId, OrigemOrdemCompra origem,
                                      StatusOrdemCompra status, List<ItemResponse> itens, BigDecimal valorTotal,
                                      String criadaPor, Instant criadaEm, Instant emitidaEm,
                                      Instant recebidaEm, String recebidaPor) {
        static OrdemCompraResponse de(OrdemCompra o) {
            return new OrdemCompraResponse(o.getId(), o.getFornecedorId(), o.getOrigem(), o.getStatus(),
                    o.getItens().stream().map(ItemResponse::de).toList(), o.getValorTotal(),
                    o.getCriadaPor(), o.getCriadaEm(), o.getEmitidaEm(), o.getRecebidaEm(), o.getRecebidaPor());
        }
    }
}
