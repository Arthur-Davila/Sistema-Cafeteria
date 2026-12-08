package com.cafeteria.backend.estoque;

import com.cafeteria.aplicacao.assinatura.exception.IntegracaoPagamentoIndisponivelException;
import com.cafeteria.aplicacao.assinatura.exception.RecursoAssinaturaNaoEncontradoException;
import com.cafeteria.estoque.domain.model.EstoqueInsuficienteException;
import com.cafeteria.estoque.domain.model.LoteDuplicadoException;
import com.cafeteria.estoque.domain.model.LoteNaoEncontradoException;
import org.springframework.dao.DataIntegrityViolationException;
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

    @ExceptionHandler(RecursoAssinaturaNaoEncontradoException.class)
    public ResponseEntity<ErroApi> recursoAssinaturaNaoEncontrado(
            RecursoAssinaturaNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler(IntegracaoPagamentoIndisponivelException.class)
    public ResponseEntity<ErroApi> integracaoIndisponivel(
            IntegracaoPagamentoIndisponivelException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler({LoteDuplicadoException.class, EstoqueInsuficienteException.class, IllegalStateException.class})
    public ResponseEntity<ErroApi> conflito(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroApi> conflitoPersistencia(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroApi("Conflito de dados: verifique unicidade e relacionamentos"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroApi> requisicaoInvalida(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ErroApi(exception.getMessage()));
    }

    public record ErroApi(String erro) {
    }
}
