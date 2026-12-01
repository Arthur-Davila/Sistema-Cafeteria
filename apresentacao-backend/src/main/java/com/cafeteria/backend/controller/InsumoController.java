package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.service.InsumoService;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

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
        return ResponseEntity.status(HttpStatus.CREATED).body(insumoService.cadastrar(insumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Insumo> atualizar(@PathVariable Long id, @RequestBody InsumoRequest request) {
        Insumo insumo = new Insumo(
                request.nome(),
                request.unidadeMedida(),
                request.quantidadeEstoque(),
                request.quantidadeMinima()
        );
        return ResponseEntity.ok(insumoService.atualizar(id, insumo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        insumoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    public record InsumoRequest(String nome, UnidadeMedida unidadeMedida, BigDecimal quantidadeEstoque, BigDecimal quantidadeMinima) {}
}