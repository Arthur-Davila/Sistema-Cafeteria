package com.cafeteria.infraestrutura.acesso.seguranca;

import com.cafeteria.acesso.domain.model.CodificadorSenha;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** F14 RN3 - A senha e guardada com BCrypt (hash com sal; nao da para descriptografar). */
@Component
public class CodificadorSenhaBCrypt implements CodificadorSenha {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String codificar(String senhaPura) {
        return encoder.encode(senhaPura);
    }

    @Override
    public boolean confere(String senhaPura, String senhaCodificada) {
        return senhaPura != null && senhaCodificada != null && encoder.matches(senhaPura, senhaCodificada);
    }
}
