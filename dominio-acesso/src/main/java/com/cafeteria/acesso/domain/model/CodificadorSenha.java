package com.cafeteria.acesso.domain.model;

/**
 * Porta do dominio para criptografar senhas (F14 RN3).
 * A implementacao (BCrypt) fica na infraestrutura; o dominio nao conhece o algoritmo.
 */
public interface CodificadorSenha {

    String codificar(String senhaPura);

    boolean confere(String senhaPura, String senhaCodificada);
}
