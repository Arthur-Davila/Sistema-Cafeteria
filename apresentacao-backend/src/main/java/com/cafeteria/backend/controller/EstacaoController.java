package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.model.SetorId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** F04: estações de produção (KDS) e a fila de cada uma. */
@RestController
@RequestMapping("/api/estacoes")
@Tag(name = "Estações de produção / KDS (F04)")
public class EstacaoController {

    public record NovaEstacao(String nome, UUID setorId) {}
    public record EntradaDto(UUID pedidoId, int minutos, Instant entrouEm) {}
    public record EstacaoDto(UUID id, String nome, UUID setorId, String setor, boolean ativa, boolean lotada,
                             int minutosDeEspera, List<EntradaDto> fila) {
        static EstacaoDto de(EstacaoDeProducao e, Map<SetorId, String> nomesDosSetores) {
            return new EstacaoDto(e.id().valor(), e.nome(), e.setorId().valor(), nomesDosSetores.get(e.setorId()), e.ativa(), e.lotada(), e.minutosDeEspera(),
                    e.fila().stream().map(f -> new EntradaDto(f.pedidoId().valor(), f.minutos(), f.entrouEm())).toList());
        }
    }

    private final EstacaoServico estacoes;
    private final PedidoServico pedidos;
    private final SetorServico setores;

    public EstacaoController(EstacaoServico estacoes, PedidoServico pedidos, SetorServico setores) {
        this.estacoes = estacoes;
        this.pedidos = pedidos;
        this.setores = setores;
    }

    private EstacaoDto dto(EstacaoDeProducao e) {
        return EstacaoDto.de(e, setores.nomesPorId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra estação de produção")
    public EstacaoDto cadastrar(@RequestBody NovaEstacao corpo) {
        return dto(estacoes.cadastrar(corpo.nome(), new SetorId(corpo.setorId())));
    }

    @GetMapping
    @Operation(summary = "Lista estações com ocupação")
    public List<EstacaoDto> listar() {
        return estacoes.listar().stream().map(this::dto).toList();
    }

    @GetMapping("/{id}/fila")
    @Operation(summary = "Fila de preparo da estação (F04.5)")
    public EstacaoDto fila(@PathVariable UUID id) {
        return dto(estacoes.buscar(new EstacaoId(id)));
    }

    @PostMapping("/{id}/ativar")
    @Operation(summary = "Ativa a estação")
    public EstacaoDto ativar(@PathVariable UUID id) {
        return dto(estacoes.ativar(new EstacaoId(id)));
    }

    @PostMapping("/{id}/desativar")
    @Operation(summary = "Desativa a estação")
    public EstacaoDto desativar(@PathVariable UUID id) {
        return dto(estacoes.desativar(new EstacaoId(id)));
    }

    @PostMapping("/reprocessar-fila")
    @Operation(summary = "Reavalia pedidos EM_ESPERA quando a capacidade liberar")
    public void reprocessar() {
        pedidos.reprocessarFilaDeEspera();
    }
}
