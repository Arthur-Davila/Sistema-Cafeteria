package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.checkout.CheckoutServico;
import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.aplicacao.checkout.ResultadoDoCheckout;
import com.cafeteria.aplicacao.checkout.SituacaoDoCheckout;
import com.cafeteria.aplicacao.pagamento.PagamentoServico;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.aplicacao.promocoes.service.PedidoPromocaoServico;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.model.StatusDaTransacao;
import com.cafeteria.pagamento.domain.model.StatusDoPagamento;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** F06: pagamento do pedido com split, idempotencia e estorno automatico. */
@RestController
@RequestMapping("/api/pedidos/{pedidoId}/pagamento")
@Tag(name = "Pagamento (F06)")
public class PagamentoController {

    public record Parcela(
            FormaDePagamento forma,
            BigDecimal valor,
            String chaveDeIdempotencia,
            UUID clienteId,
            UUID caixaId) {}

    public record TransacaoDto(
            UUID id,
            FormaDePagamento forma,
            BigDecimal valor,
            StatusDaTransacao status,
            String chaveDeIdempotencia,
            Instant criadaEm) {}

    public record PagamentoDto(
            UUID id,
            UUID pedidoId,
            BigDecimal valorTotal,
            BigDecimal valorAprovado,
            BigDecimal valorRestante,
            StatusDoPagamento status,
            List<TransacaoDto> transacoes) {

        static PagamentoDto de(Pagamento p) {
            return new PagamentoDto(
                    p.id().valor(),
                    p.pedidoId().valor(),
                    p.valorTotal().valor(),
                    p.valorAprovado().valor(),
                    p.valorRestante().valor(),
                    p.status(),
                    p.transacoes().stream()
                            .map(t -> new TransacaoDto(
                                    t.id().valor(),
                                    t.forma(),
                                    t.valor().valor(),
                                    t.status(),
                                    t.chaveDeIdempotencia(),
                                    t.criadaEm()))
                            .toList());
        }
    }

    public record ResultadoDto(
            SituacaoDoCheckout situacao,
            String mensagem,
            PedidoController.PedidoDto pedido,
            PagamentoDto pagamento) {}

    private final CheckoutServico checkout;
    private final PagamentoServico pagamentos;
    private final SetorServico setores;
    private final PedidoPromocaoServico promocoes;

    public PagamentoController(
            CheckoutServico checkout,
            PagamentoServico pagamentos,
            SetorServico setores,
            PedidoPromocaoServico promocoes) {
        this.checkout = checkout;
        this.pagamentos = pagamentos;
        this.setores = setores;
        this.promocoes = promocoes;
    }

    @PostMapping
    @Operation(summary = "Paga o pedido com uma ou mais formas (split) e aplica as promocoes elegiveis")
    public ResultadoDto pagar(@PathVariable UUID pedidoId, @RequestBody List<Parcela> parcelas) {
        PedidoId id = new PedidoId(pedidoId);

        if (!pagamentos.existeParaPedido(id)) {
            promocoes.recalcularParaPagamento(id);
        }

        List<ParcelaDePagamento> entrada = parcelas.stream()
                .map(p -> new ParcelaDePagamento(
                        p.forma(),
                        new Dinheiro(p.valor()),
                        p.chaveDeIdempotencia(),
                        p.clienteId() == null ? null : new ClienteId(p.clienteId()),
                        p.caixaId() == null ? null : new CaixaId(p.caixaId())))
                .toList();

        ResultadoDoCheckout r = checkout.pagar(id, entrada);

        if (r.situacao() == SituacaoDoCheckout.CONFIRMADO) {
            promocoes.registrarUsoDoCupom(id);
        }

        return new ResultadoDto(
                r.situacao(),
                r.mensagem(),
                PedidoController.PedidoDto.de(r.pedido(), setores.nomesPorId()),
                r.pagamento() == null ? null : PagamentoDto.de(r.pagamento()));
    }

    @GetMapping
    @Operation(summary = "Consulta o pagamento do pedido")
    public PagamentoDto buscar(@PathVariable UUID pedidoId) {
        return PagamentoDto.de(pagamentos.buscarPorPedido(new PedidoId(pedidoId)));
    }
}