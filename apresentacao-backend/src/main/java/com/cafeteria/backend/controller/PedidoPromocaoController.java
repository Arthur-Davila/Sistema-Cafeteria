package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.promocoes.model.ResultadoCarrinho;
import com.cafeteria.aplicacao.promocoes.service.PedidoPromocaoServico;
import com.cafeteria.compartilhado.domain.PedidoId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos/{pedidoId}/promocoes")
public class PedidoPromocaoController {
    public record CotacaoRequest(String cpf) {}
    public record AplicarCupomRequest(String cpf, String codigo) {}

    private final PedidoPromocaoServico promocoes;

    public PedidoPromocaoController(PedidoPromocaoServico promocoes) {
        this.promocoes = promocoes;
    }

    @PostMapping("/cotacao")
    public ResultadoCarrinho cotar(@PathVariable UUID pedidoId, @RequestBody CotacaoRequest request) {
        return promocoes.cotar(new PedidoId(pedidoId), request.cpf());
    }

    @PostMapping("/cupom")
    public ResultadoCarrinho aplicarCupom(
            @PathVariable UUID pedidoId, @RequestBody AplicarCupomRequest request) {
        return promocoes.aplicarCupom(new PedidoId(pedidoId), request.cpf(), request.codigo());
    }

    @DeleteMapping("/cupom")
    public ResultadoCarrinho removerCupom(@PathVariable UUID pedidoId) {
        return promocoes.removerCupom(new PedidoId(pedidoId));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> tratarRegraPromocional(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of("erro", ex.getMessage() == null ? "Não foi possível aplicar a promoção." : ex.getMessage()));
    }
}
