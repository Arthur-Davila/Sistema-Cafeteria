package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.assinatura.service.AssinaturaService;
import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/graos")
public class GraoController {

    private final AssinaturaService service;

    public GraoController(AssinaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<GraoAssinatura> listar() {
        return service.listarGraos();
    }

    @GetMapping("/disponiveis")
    public List<GraoAssinatura> disponiveis() {
        return service.listarGraosDisponiveis();
    }

    @GetMapping("/{id}/similares")
    public List<GraoAssinatura> similares(@PathVariable Long id) {
        return service.listarGraosSimilares(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GraoAssinatura cadastrar(@RequestBody GraoRequest request) {
        return service.cadastrarGrao(
                request.nome(),
                request.torra(),
                request.notasSensoriais(),
                request.estoqueUnidades());
    }

    @PutMapping("/{id}")
    public GraoAssinatura atualizar(@PathVariable Long id, @RequestBody GraoRequest request) {
        return service.atualizarGrao(
                id,
                request.nome(),
                request.torra(),
                request.notasSensoriais(),
                request.estoqueUnidades());
    }

    @PatchMapping("/{id}/ativar")
    public GraoAssinatura ativar(@PathVariable Long id) {
        return service.ativarGrao(id);
    }

    @PatchMapping("/{id}/inativar")
    public GraoAssinatura inativar(@PathVariable Long id) {
        return service.inativarGrao(id);
    }

    @PatchMapping("/{id}/estoque")
    public GraoAssinatura estoque(@PathVariable Long id, @RequestBody EstoqueGraoRequest request) {
        return service.atualizarEstoqueGrao(id, request.estoqueUnidades());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluirGrao(id);
    }

    public record GraoRequest(
            String nome,
            TorraCafe torra,
            Set<String> notasSensoriais,
            int estoqueUnidades) {
    }

    public record EstoqueGraoRequest(int estoqueUnidades) {
    }
}
