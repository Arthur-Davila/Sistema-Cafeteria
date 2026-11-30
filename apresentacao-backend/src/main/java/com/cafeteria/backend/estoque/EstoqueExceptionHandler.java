package com.cafeteria.backend.estoque;

import com.cafeteria.estoque.domain.model.EstoqueInsuficienteException;
import com.cafeteria.estoque.domain.model.LoteDuplicadoException;
import com.cafeteria.estoque.domain.model.LoteNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class EstoqueExceptionHandler {
    @ExceptionHandler(LoteNaoEncontradoException.class)
    public ResponseEntity<ErroApi> loteNaoEncontrado(LoteNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler({LoteDuplicadoException.class, EstoqueInsuficienteException.class, IllegalStateException.class})
    public ResponseEntity<ErroApi> conflito(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroApi> requisicaoInvalida(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ErroApi(exception.getMessage()));
    }

    public record ErroApi(String erro) {
    }
}
