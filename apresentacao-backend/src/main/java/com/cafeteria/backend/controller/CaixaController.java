package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.aplicacao.pagamento.ConsultaFinanceiraServico;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.StatusDaTransacao;
import com.cafeteria.pagamento.domain.model.StatusDoCaixa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** F06: caixa (abertura, fechamento, quebra) e consultas do gerente por período (F06.7). */
@RestController
@RequestMapping("/api")
@Tag(name = "Caixa e consultas financeiras (F06)")
public class CaixaController {

    public record AberturaDeCaixa(UUID operadorId, BigDecimal valorInicial) {}
    public record FechamentoDeCaixa(BigDecimal valorContado) {}
    public record Justificativa(UUID gerenteId, String texto) {}
    public record AjusteDeValor(UUID responsavelId, BigDecimal valor, String motivo) {}

    public record CaixaDto(UUID id, UUID operadorId, StatusDoCaixa status, BigDecimal valorInicial,
                           BigDecimal valorEsperadoEmGaveta, BigDecimal totalDeSangrias, BigDecimal totalDeSuprimentos,
                           BigDecimal valorInformado, BigDecimal quebra,
                           String justificativa, boolean pendenteDeJustificativa) {
        static CaixaDto de(Caixa c) {
            return new CaixaDto(c.id().valor(), c.operadorId().valor(), c.status(), c.valorInicial().valor(),
                    c.valorEsperadoEmGaveta().valor(), c.totalDeSangrias().valor(), c.totalDeSuprimentos().valor(),
                    c.valorInformado() == null ? null : c.valorInformado().valor(),
                    c.quebra().map(q -> q.diferenca()).orElse(null),
                    c.quebra().map(q -> q.justificativa()).orElse(null), c.pendenteDeJustificativa());
        }
    }
    public record TransacaoPeriodoDto(UUID id, FormaDePagamento forma, BigDecimal valor, StatusDaTransacao status,
                                      Instant criadaEm) {}
    public record MovimentoDto(String caixaId, String operadorId, UUID pedidoId, BigDecimal valor, Instant em) {}

    private final CaixaServico caixas;
    private final ConsultaFinanceiraServico consulta;

    public CaixaController(CaixaServico caixas, ConsultaFinanceiraServico consulta) {
        this.caixas = caixas;
        this.consulta = consulta;
    }

    @PostMapping("/caixas")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abre o caixa com o valor inicial da gaveta")
    public CaixaDto abrir(@RequestBody AberturaDeCaixa corpo) {
        return CaixaDto.de(caixas.abrir(new FuncionarioId(corpo.operadorId()), new Dinheiro(corpo.valorInicial())));
    }

    @GetMapping("/caixas/aberto")
    @Operation(summary = "Consulta o caixa aberto de um operador")
    public ResponseEntity<CaixaDto> aberto(@RequestParam UUID operadorId) {
        return caixas.buscarAbertoDoOperador(new FuncionarioId(operadorId))
                .map(CaixaDto::de)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/caixas/{id}")
    @Operation(summary = "Consulta o caixa")
    public CaixaDto buscar(@PathVariable UUID id) {
        return CaixaDto.de(caixas.buscar(new CaixaId(id)));
    }

    @PostMapping("/caixas/{id}/sangrias")
    @Operation(summary = "Retira dinheiro da gaveta para o cofre durante o turno")
    public CaixaDto sangria(@PathVariable UUID id, @RequestBody AjusteDeValor corpo) {
        return CaixaDto.de(caixas.registrarSangria(new CaixaId(id), new FuncionarioId(corpo.responsavelId()),
                new Dinheiro(corpo.valor()), corpo.motivo()));
    }

    @PostMapping("/caixas/{id}/suprimentos")
    @Operation(summary = "Coloca dinheiro na gaveta durante o turno (por exemplo, troco)")
    public CaixaDto suprimento(@PathVariable UUID id, @RequestBody AjusteDeValor corpo) {
        return CaixaDto.de(caixas.registrarSuprimento(new CaixaId(id), new FuncionarioId(corpo.responsavelId()),
                new Dinheiro(corpo.valor()), corpo.motivo()));
    }

    @PostMapping("/caixas/{id}/fechamento")
    @Operation(summary = "Fecha o caixa informando o valor contado; diferença vira quebra pendente")
    public CaixaDto fechar(@PathVariable UUID id, @RequestBody FechamentoDeCaixa corpo) {
        return CaixaDto.de(caixas.fechar(new CaixaId(id), new Dinheiro(corpo.valorContado())));
    }

    @PostMapping("/caixas/{id}/quebra/justificativa")
    @Operation(summary = "Gerente justifica a quebra de caixa por escrito")
    public CaixaDto justificar(@PathVariable UUID id, @RequestBody Justificativa corpo) {
        return CaixaDto.de(caixas.justificarQuebra(new CaixaId(id), new FuncionarioId(corpo.gerenteId()), corpo.texto()));
    }

    @GetMapping("/financeiro/transacoes")
    @Operation(summary = "F06.7: transações do período [de, ate)")
    public List<TransacaoPeriodoDto> transacoes(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant de,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant ate) {
        return consulta.transacoesDoPeriodo(de, ate).stream()
                .map(t -> new TransacaoPeriodoDto(t.id().valor(), t.forma(), t.valor().valor(), t.status(), t.criadaEm()))
                .toList();
    }

    @GetMapping("/financeiro/movimentos-de-caixa")
    @Operation(summary = "F06.7: movimentações de caixa do período [de, ate)")
    public List<MovimentoDto> movimentos(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant de,
                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant ate) {
        return consulta.movimentacoesDeCaixaDoPeriodo(de, ate).stream()
                .map(m -> new MovimentoDto(m.caixaId(), m.operadorId(), m.movimento().pedidoId().valor(),
                        m.movimento().valor().valor(), m.movimento().em()))
                .toList();
    }
}
