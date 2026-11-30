package com.cafeteria.backend.controller;

import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import com.cafeteria.infraestrutura.persistence.InsumoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoRepository insumoRepository;

    public InsumoController(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    @GetMapping
    public List<Insumo> listar() {
        return insumoRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Insumo> cadastrar(@RequestBody InsumoRequest request) {
        Insumo insumo = new Insumo(
                request.nome(),
                request.unidadeMedida(),
                request.quantidadeEstoque(),
                request.quantidadeMinima()
        );
        Insumo salvo = insumoRepository.save(insumo);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // DTO (record) para receber os dados do JSON
    public record InsumoRequest(
            String nome,
            UnidadeMedida unidadeMedida,
            BigDecimal quantidadeEstoque,
            BigDecimal quantidadeMinima
    ) {}
}