package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pedido.domain.model.StatusPedido;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** F04: pedido omnichannel (app, totem e balcão), preparo e cancelamento. */
@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos (F04)")
public class PedidoController {

    public record NovoPedido(Canal canal, UUID clienteId) {}
    public record NovoItem(UUID produtoId, int quantidade) {}
    public record AprovacaoDeCancelamento(UUID gerenteId) {}

    public record ItemDto(UUID produtoId, String nome, BigDecimal precoUnitario, int quantidade, BigDecimal subtotal,
                          String setor) {}
    public record HistoricoDto(StatusPedido status, Instant em, String observacao) {}
    public record PedidoDto(UUID id, Canal canal, StatusPedido status, boolean emFilaDeEspera, int minutosEstimados,
                            boolean cancelamentoPendenteDeAprovacao, BigDecimal subtotal,
                            BigDecimal descontoPromocional, BigDecimal total, List<ItemDto> itens,
                            List<HistoricoDto> historico) {
        static PedidoDto de(Pedido p, Map<SetorId, String> nomesDosSetores) {
            return new PedidoDto(p.id().valor(), p.canal(), p.status(), p.emFilaDeEspera(), p.minutosEstimados(),
                    p.cancelamentoPendenteDeAprovacao(), p.subtotal().valor(), p.descontoPromocional().valor(),
                    p.total().valor(),
                    p.itens().stream().map(i -> new ItemDto(i.produtoId().valor(), i.nomeProduto(),
                            i.precoUnitario().valor(), i.quantidade(), i.subtotal().valor(),
                            nomesDosSetores.getOrDefault(i.setor(), i.setor().toString()))).toList(),
                    p.historico().stream().map(h -> new HistoricoDto(h.status(), h.em(), h.observacao())).toList());
        }
    }

    private final PedidoServico pedidos;
    private final CancelamentoServico cancelamento;
    private final SetorServico setores;

    public PedidoController(PedidoServico pedidos, CancelamentoServico cancelamento, SetorServico setores) {
        this.pedidos = pedidos;
        this.cancelamento = cancelamento;
        this.setores = setores;
    }

    private PedidoDto dto(Pedido p) {
        return PedidoDto.de(p, setores.nomesPorId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inicia um pedido em um canal (APP, TOTEM ou BALCAO)")
    public PedidoDto iniciar(@RequestBody NovoPedido corpo) {
        ClienteId cliente = corpo.clienteId() == null ? null : new ClienteId(corpo.clienteId());
        return dto(pedidos.iniciar(corpo.canal(), cliente));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta o pedido e o histórico de status")
    public PedidoDto buscar(@PathVariable UUID id) {
        return dto(pedidos.buscar(new PedidoId(id)));
    }

    @GetMapping
    @Operation(summary = "Lista pedidos por status")
    public List<PedidoDto> listar(@RequestParam StatusPedido status) {
        return pedidos.listarPorStatus(status).stream().map(this::dto).toList();
    }

    @PostMapping("/{id}/itens")
    @Operation(summary = "Adiciona item ao pedido")
    public PedidoDto adicionarItem(@PathVariable UUID id, @RequestBody NovoItem item) {
        return dto(pedidos.adicionarItem(new PedidoId(id), new ProdutoId(item.produtoId()), item.quantidade()));
    }

    @DeleteMapping("/{id}/itens/{produtoId}")
    @Operation(summary = "Remove item do pedido")
    public PedidoDto removerItem(@PathVariable UUID id, @PathVariable UUID produtoId) {
        return dto(pedidos.removerItem(new PedidoId(id), new ProdutoId(produtoId)));
    }

    @PostMapping("/{id}/iniciar-preparo")
    @Operation(summary = "Inicia o preparo (cozinha/bar)")
    public PedidoDto iniciarPreparo(@PathVariable UUID id) {
        return dto(pedidos.iniciarPreparo(new PedidoId(id)));
    }

    @PostMapping("/{id}/pronto")
    @Operation(summary = "Marca o pedido como pronto")
    public PedidoDto pronto(@PathVariable UUID id) {
        return dto(pedidos.marcarComoPronto(new PedidoId(id)));
    }

    @PostMapping("/{id}/entregar")
    @Operation(summary = "Entrega o pedido ao cliente")
    public PedidoDto entregar(@PathVariable UUID id) {
        return dto(pedidos.entregar(new PedidoId(id)));
    }

    @PostMapping("/{id}/cancelamento")
    @Operation(summary = "Cancela (até RECEBIDO) ou solicita cancelamento (EM_PREPARO), com estorno e devolução de estoque")
    public PedidoDto cancelar(@PathVariable UUID id) {
        return dto(cancelamento.solicitar(new PedidoId(id)));
    }

    @PostMapping("/{id}/cancelamento/aprovar")
    @Operation(summary = "Gerente aprova o cancelamento de pedido em preparo")
    public PedidoDto aprovar(@PathVariable UUID id, @RequestBody AprovacaoDeCancelamento corpo) {
        return dto(cancelamento.aprovar(new PedidoId(id), new FuncionarioId(corpo.gerenteId())));
    }

    @PostMapping("/{id}/cancelamento/negar")
    @Operation(summary = "Gerente nega o cancelamento de pedido em preparo")
    public PedidoDto negar(@PathVariable UUID id) {
        return dto(cancelamento.negar(new PedidoId(id)));
    }
}
