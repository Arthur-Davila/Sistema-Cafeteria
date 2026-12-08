package com.cafeteria.backend.acesso;

import com.cafeteria.aplicacao.acesso.service.FuncionarioAutenticado;
import com.cafeteria.aplicacao.acesso.service.FuncionarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * F14.4 e F14.5 - Login e troca de senha.
 * Simplificacao do trabalho: o login devolve quem entrou e a tela guarda a matricula,
 * enviando-a no cabecalho X-Matricula para registrar quem fez cada operacao.
 */
@RestController
@RequestMapping("/api/acesso")
public class AcessoController {

    private final FuncionarioService funcionarios;

    public AcessoController(FuncionarioService funcionarios) {
        this.funcionarios = funcionarios;
    }

    @PostMapping("/login")
    public FuncionarioAutenticado login(@RequestBody LoginRequest request) {
        return funcionarios.autenticar(request.matricula(), request.senha());
    }

    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(@RequestHeader("X-Matricula") String matricula,
                             @RequestBody AlterarSenhaRequest request) {
        funcionarios.alterarSenha(matricula, request.senhaAtual(), request.novaSenha());
    }

    public record LoginRequest(String matricula, String senha) {
    }

    public record AlterarSenhaRequest(String senhaAtual, String novaSenha) {
    }
}
