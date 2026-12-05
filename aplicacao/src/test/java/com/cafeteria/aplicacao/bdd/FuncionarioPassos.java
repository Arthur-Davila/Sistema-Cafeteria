package com.cafeteria.aplicacao.bdd;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.acesso.domain.model.PerfilAcesso;
import com.cafeteria.aplicacao.acesso.service.CadastrarFuncionarioComando;
import com.cafeteria.aplicacao.acesso.service.FuncionarioResumo;
import com.cafeteria.aplicacao.bdd.suporte.Mundo;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Passos do F14 - Gestao de Funcionarios. */
public class FuncionarioPassos {

    private Boolean loginAceito;

    private Mundo mundo() {
        return Mundo.atual();
    }

    @Dado("que existe o funcionário {string} com perfil {string} e senha {string}")
    public void existeFuncionario(String matricula, String perfil, String senha) {
        mundo().funcionarioService.cadastrar(new CadastrarFuncionarioComando(
                matricula, "Funcionario " + matricula, PerfilAcesso.valueOf(perfil), senha));
    }

    @Quando("o gerente cadastra o funcionário {string} de nome {string} com perfil {string} e senha {string}")
    public void cadastra(String matricula, String nome, String perfil, String senha) {
        mundo().tentar(() -> mundo().funcionarioService.cadastrar(
                new CadastrarFuncionarioComando(matricula, nome, PerfilAcesso.valueOf(perfil), senha)));
    }

    @Quando("o gerente cadastra o funcionário {string} de nome {string} sem perfil e com senha {string}")
    public void cadastraSemPerfil(String matricula, String nome, String senha) {
        mundo().tentar(() -> mundo().funcionarioService.cadastrar(
                new CadastrarFuncionarioComando(matricula, nome, null, senha)));
    }

    @Quando("{string} tenta entrar com a senha {string}")
    public void tentaEntrar(String matricula, String senha) {
        mundo().tentar(() -> mundo().funcionarioService.autenticar(matricula, senha));
        loginAceito = mundo().erro == null;
    }

    @Quando("o gerente inativa o funcionário {string}")
    public void inativa(String matricula) {
        mundo().tentar(() -> mundo().funcionarioService.inativar(matricula));
    }

    @Quando("o gerente altera o perfil de {string} para {string}")
    public void alteraPerfil(String matricula, String perfil) {
        mundo().tentar(() -> mundo().funcionarioService.alterarPerfil(matricula, PerfilAcesso.valueOf(perfil)));
    }

    @Quando("{string} troca a senha {string} pela senha {string}")
    public void trocaSenha(String matricula, String atual, String nova) {
        mundo().tentar(() -> mundo().funcionarioService.alterarSenha(matricula, atual, nova));
        assertNull(mundo().erro, () -> "troca de senha falhou: " + mundo().erro.getMessage());
    }

    @Entao("o funcionário {string} deve estar ativo com perfil {string}")
    public void deveEstarAtivo(String matricula, String perfil) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        FuncionarioResumo f = mundo().funcionarioService.buscar(matricula);
        assertTrue(f.ativo());
        assertEquals(PerfilAcesso.valueOf(perfil), f.perfil());
    }

    @Entao("a senha do funcionário {string} não deve ficar guardada em texto puro")
    public void senhaCriptografada(String matricula) {
        Funcionario f = mundo().funcionarios.buscarPorMatricula(new Matricula(matricula)).orElseThrow();
        assertNotEquals("cafe2026!", f.getSenhaCodificada());
        assertFalse(f.getSenhaCodificada().contains("cafe2026!"));
    }

    @Entao("o login deve ser aceito")
    public void loginAceito() {
        assertEquals(Boolean.TRUE, loginAceito, "esperava login aceito");
    }

    @Entao("o login deve ser recusado")
    public void loginRecusado() {
        assertEquals(Boolean.FALSE, loginAceito, "esperava login recusado");
        assertEquals("matricula ou senha invalida", mundo().erro.getMessage());
    }
}
