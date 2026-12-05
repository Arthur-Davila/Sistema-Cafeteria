package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.acesso.domain.model.CodificadorSenha;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Substitui o BCrypt nos testes: rapido e previsivel, mas nunca guarda a senha como foi digitada. */
public class CodificadorSenhaFalso implements CodificadorSenha {

    @Override
    public String codificar(String senhaPura) {
        return "hash:" + Base64.getEncoder().encodeToString(
                new StringBuilder(senhaPura).reverse().toString().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean confere(String senhaPura, String senhaCodificada) {
        return senhaPura != null && codificar(senhaPura).equals(senhaCodificada);
    }
}
