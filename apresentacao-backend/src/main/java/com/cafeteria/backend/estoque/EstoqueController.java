package com.cafeteria.backend.estoque;

import com.cafeteria.aplicacao.estoque.model.AlertaValidade;
import com.cafeteria.aplicacao.estoque.model.RelatorioRecall;
import com.cafeteria.aplicacao.estoque.service.EstoqueService;
import com.cafeteria.estoque.domain.model.ConsumoLote;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import com.cafeteria.estoque.domain.model.MovimentacaoLote;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {
    private final EstoqueService estoque;

    public EstoqueController(EstoqueService estoque) {
        this.estoque = estoque;
    }

    @PostMapping("/lotes")
    @ResponseStatus(HttpStatus.CREATED)
    public LoteEstoque receberLote(@RequestBody ReceberLoteRequest request) {
        return estoque.receberLote(
                request.codigoLote(),
                request.codigoInsumo(),
                request.nomeInsumo(),
                request.unidadeMedida(),
                request.quantidade(),
                request.dataEntrada(),
                request.dataValidade(),
                request.dataTorra(),
                request.fornecedorId(),
                request.recebidoPor());
    }

    @PostMapping("/consumos")
    public List<ConsumoLote> consumir(@RequestBody ConsumirEstoqueRequest request) {
        return estoque.consumir(
                request.codigoInsumo(),
                request.quantidade(),
                request.pedidoId(),
                request.clienteId(),
                request.responsavelId());
    }

    @GetMapping("/alertas/validade")
    public List<AlertaValidade> alertasValidade(@RequestParam(defaultValue = "7") int dias) {
        return estoque.alertasValidade(dias);
    }

    @GetMapping("/lotes/{codigoLote}/historico")
    public List<MovimentacaoLote> historico(@PathVariable String codigoLote) {
        return estoque.historico(codigoLote);
    }

    @GetMapping("/recall/{codigoLote}")
    public RelatorioRecall recall(@PathVariable String codigoLote) {
        return estoque.consultarRecall(codigoLote);
    }

    @PostMapping("/lotes/{codigoLote}/torragem")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registrarTorragem(
            @PathVariable String codigoLote, @RequestBody MovimentarLoteRequest request) {
        estoque.registrarTorragem(codigoLote, request.dataTorra(), request.responsavelId());
    }

    @PostMapping("/lotes/{codigoLote}/abertura")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registrarAbertura(
            @PathVariable String codigoLote, @RequestBody MovimentarLoteRequest request) {
        estoque.registrarAbertura(codigoLote, request.responsavelId());
    }

    @PostMapping("/lotes/{codigoLote}/perdas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registrarPerda(
            @PathVariable String codigoLote, @RequestBody MovimentarLoteRequest request) {
        estoque.registrarPerda(
                codigoLote, request.quantidade(), request.responsavelId(), request.observacao());
    }

    @PostMapping("/lotes/{codigoLote}/descartes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void descartar(
            @PathVariable String codigoLote, @RequestBody MovimentarLoteRequest request) {
        estoque.descartar(
                codigoLote, request.quantidade(), request.responsavelId(), request.observacao());
    }

    @PutMapping("/lotes/{codigoLote}/movimentacoes/{movimentacaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editarMovimentacao(
            @PathVariable String codigoLote,
            @PathVariable UUID movimentacaoId,
            @RequestBody EditarMovimentacaoRequest request) {
        estoque.editarMovimentacao(
                codigoLote,
                movimentacaoId,
                request.quantidade(),
                request.dataTorra(),
                request.responsavelId(),
                request.observacao());
    }

    @DeleteMapping("/lotes/{codigoLote}/movimentacoes/{movimentacaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerMovimentacao(
            @PathVariable String codigoLote,
            @PathVariable UUID movimentacaoId) {
        estoque.removerMovimentacao(codigoLote, movimentacaoId);
    }
}
