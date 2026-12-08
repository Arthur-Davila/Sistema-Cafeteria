package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.service.InsumoService;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @GetMapping
    public List<Insumo> listar() {
        return insumoService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<Insumo> cadastrar(@RequestBody InsumoRequest request) {
        Insumo insumo = new Insumo(
                request.nome(),
                request.unidadeMedida(),
                request.quantidadeEstoque(),
                request.quantidadeMinima()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(insumoService.cadastrar(insumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Insumo> atualizar(
            @PathVariable Long id,
            @RequestBody InsumoRequest request) {

        Insumo insumo = new Insumo(
                request.nome(),
                request.unidadeMedida(),
                request.quantidadeEstoque(),
                request.quantidadeMinima()
        );

        return ResponseEntity.ok(insumoService.atualizar(id, insumo));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Insumo> inativar(@PathVariable Long id) {
        return ResponseEntity.ok(insumoService.inativar(id));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Insumo> ativar(@PathVariable Long id) {
        return ResponseEntity.ok(insumoService.ativar(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        insumoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> tratarRegraNegocio(
            RuntimeException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of("erro", ex.getMessage()));
    }

    public record InsumoRequest(
            String nome,
            UnidadeMedida unidadeMedida,
            BigDecimal quantidadeEstoque,
            BigDecimal quantidadeMinima
    ) {
    }
}