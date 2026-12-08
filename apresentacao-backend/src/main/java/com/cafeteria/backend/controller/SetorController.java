package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** F04.4: setores produtivos e o vínculo de cada produto com o setor que o produz. */
@RestController
@RequestMapping("/api/setores")
@Tag(name = "Setores de produção (F04.4)")
public class SetorController {

    public record NovoSetor(String nome) {}
    public record Vinculo(UUID produtoId) {}
    public record SetorDto(UUID id, String nome, boolean ativo) {
        static SetorDto de(SetorDeProducao s) {
            return new SetorDto(s.id().valor(), s.nome(), s.ativo());
        }
    }
    public record ProdutoComSetorDto(UUID produtoId, String produto, UUID setorId, String setor) {}

    private final SetorServico setores;
    private final PortaDeCardapio cardapio;

    public SetorController(SetorServico setores, PortaDeCardapio cardapio) {
        this.setores = setores;
        this.cardapio = cardapio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um setor produtivo")
    public SetorDto cadastrar(@RequestBody NovoSetor corpo) {
        return SetorDto.de(setores.cadastrar(corpo.nome()));
    }

    @GetMapping
    @Operation(summary = "Lista os setores")
    public List<SetorDto> listar() {
        return setores.listar().stream().map(SetorDto::de).toList();
    }

    @PostMapping("/{id}/ativar")
    @Operation(summary = "Ativa o setor")
    public SetorDto ativar(@PathVariable UUID id) {
        return SetorDto.de(setores.ativar(new SetorId(id)));
    }

    @PostMapping("/{id}/desativar")
    @Operation(summary = "Desativa o setor")
    public SetorDto desativar(@PathVariable UUID id) {
        return SetorDto.de(setores.desativar(new SetorId(id)));
    }

    @PostMapping("/{id}/produtos")
    @Operation(summary = "Define que o setor produz o produto")
    public void vincular(@PathVariable UUID id, @RequestBody Vinculo corpo) {
        setores.vincularProduto(new ProdutoId(corpo.produtoId()), new SetorId(id));
    }

    @GetMapping("/produtos")
    @Operation(summary = "Lista os produtos do cardápio e o setor de cada um")
    public List<ProdutoComSetorDto> produtos() {
        var nomes = setores.nomesPorId();
        var vinculos = setores.vinculos();
        return cardapio.listarAtivos().stream().map(p -> {
            SetorId setor = vinculos.get(p.id());
            return new ProdutoComSetorDto(p.id().valor(), p.nome(), setor == null ? null : setor.valor(),
                    setor == null ? null : nomes.get(setor));
        }).toList();
    }
}
