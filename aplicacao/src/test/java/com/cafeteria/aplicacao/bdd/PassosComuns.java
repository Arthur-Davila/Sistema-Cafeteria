package com.cafeteria.aplicacao.bdd;

import com.cafeteria.aplicacao.bdd.suporte.Mundo;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Entao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Passos usados por mais de uma funcionalidade. */
public class PassosComuns {

    @Before
    public void novoCenario() {
        Mundo.novo();
    }

    @Entao("a operação deve ser recusada com a mensagem {string}")
    public void operacaoRecusada(String mensagem) {
        RuntimeException erro = Mundo.atual().erro;
        assertNotNull(erro, "esperava que a operacao fosse recusada, mas ela foi aceita");
        assertEquals(mensagem, erro.getMessage());
    }
}
