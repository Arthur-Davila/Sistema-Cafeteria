package com.cafeteria.backend.compras;

import com.cafeteria.backend.estoque.EstoqueExceptionHandler.ErroApi;
import com.cafeteria.compras.domain.model.FornecedorNaoEncontradoException;
import com.cafeteria.compras.domain.model.OrdemCompraNaoEncontradaException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Erros de Compras e Fornecedores. Regras violadas (409) e dados invalidos (400) caem no handler geral. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ComprasExceptionHandler {

    @ExceptionHandler({FornecedorNaoEncontradoException.class, OrdemCompraNaoEncontradaException.class})
    public ResponseEntity<ErroApi> naoEncontrado(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroApi(exception.getMessage()));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErroApi> semLogin(MissingRequestHeaderException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErroApi("faca login para continuar"));
    }
}
