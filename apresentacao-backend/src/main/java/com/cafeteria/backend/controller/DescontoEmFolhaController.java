package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pagamento.DescontoEmFolhaServico;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** F06 RN5: o gerente desconta da folha do operador a falta apurada no fechamento do caixa. */
@RestController
@RequestMapping("/api/descontos-em-folha")
@Tag(name = "Desconto de quebra de caixa em folha (F06)")
public class DescontoEmFolhaController {

    public record NovoDesconto(UUID caixaId, UUID gerenteId, BigDecimal valor, String motivo) {}
    public record Cancelamento(UUID gerenteId, String motivo) {}
    public record DescontoDto(UUID id, UUID caixaId, UUID operadorId, BigDecimal valor, String motivo,
                              UUID decididoPor, StatusDoDesconto status, Instant criadoEm, Instant atualizadoEm,
                              String motivoDoCancelamento) {
        static DescontoDto de(DescontoEmFolha d) {
            return new DescontoDto(d.id().valor(), d.caixaId().valor(), d.operadorId().valor(), d.valor().valor(),
                    d.motivo(), d.decididoPor().valor(), d.status(), d.criadoEm(), d.atualizadoEm(),
                    d.motivoDoCancelamento());
        }
    }

    private final DescontoEmFolhaServico descontos;

    public DescontoEmFolhaController(DescontoEmFolhaServico descontos) {
        this.descontos = descontos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Gerente desconta da folha do operador a falta de um caixa já justificada")
    public DescontoDto descontar(@RequestBody NovoDesconto corpo) {
        return DescontoDto.de(descontos.descontarQuebra(new CaixaId(corpo.caixaId()),
                new FuncionarioId(corpo.gerenteId()), new Dinheiro(corpo.valor()), corpo.motivo()));
    }

    @GetMapping
    @Operation(summary = "Lista os descontos, opcionalmente só os de um operador")
    public List<DescontoDto> listar(@RequestParam(required = false) UUID operadorId) {
        List<DescontoEmFolha> lista = operadorId == null ? descontos.listarTodos()
                : descontos.listarDoOperador(new FuncionarioId(operadorId));
        return lista.stream().map(DescontoDto::de).toList();
    }

    @PostMapping("/{id}/aplicar")
    @Operation(summary = "Registra que a folha de pagamento já descontou o valor")
    public DescontoDto aplicar(@PathVariable UUID id) {
        return DescontoDto.de(descontos.aplicar(new DescontoId(id)));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Gerente cancela o desconto antes de ele ser aplicado na folha")
    public DescontoDto cancelar(@PathVariable UUID id, @RequestBody Cancelamento corpo) {
        return DescontoDto.de(descontos.cancelar(new DescontoId(id), new FuncionarioId(corpo.gerenteId()),
                corpo.motivo()));
    }
}
