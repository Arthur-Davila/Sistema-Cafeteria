package com.cafeteria.backend.acesso;

import com.cafeteria.aplicacao.acesso.service.FuncionarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/**
 * Sem nenhum gerente, ninguem conseguiria entrar para cadastrar os outros.
 * Na primeira execucao, cria o gerente ADMIN (senha em application.properties).
 * Troque a senha depois do primeiro login.
 */
@Component
public class CargaInicialAcesso implements CommandLineRunner {

    private static final Logger LOG = Logger.getLogger(CargaInicialAcesso.class.getName());

    private final FuncionarioService funcionarios;
    private final String matricula;
    private final String senha;

    public CargaInicialAcesso(FuncionarioService funcionarios,
                              @Value("${cafeteria.gerente-inicial.matricula:ADMIN}") String matricula,
                              @Value("${cafeteria.gerente-inicial.senha:admin1234}") String senha) {
        this.funcionarios = funcionarios;
        this.matricula = matricula;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (funcionarios.garantirGerenteInicial(matricula, "Gerente inicial", senha)) {
            LOG.warning("Gerente inicial criado: matricula " + matricula + ". Troque a senha apos o primeiro login.");
        }
    }
}
