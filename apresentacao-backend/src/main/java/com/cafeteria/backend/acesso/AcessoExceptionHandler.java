package com.cafeteria.backend.acesso;

import com.cafeteria.acesso.domain.model.CredenciaisInvalidasException;
import com.cafeteria.acesso.domain.model.FuncionarioNaoEncontradoException;
import com.cafeteria.backend.estoque.EstoqueExceptionHandler.ErroApi;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Erros do contexto de Acesso. Regras violadas (409) e dados invalidos (400) caem no handler geral. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AcessoExceptionHandler {

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroApi> credenciaisInvalidas(CredenciaisInvalidasException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler(FuncionarioNaoEncontradoException.class)
    public ResponseEntity<ErroApi> naoEncontrado(FuncionarioNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroApi(exception.getMessage()));
    }
}
