package com.cafeteria.backend.acesso;

import com.cafeteria.acesso.domain.model.PerfilAcesso;
import com.cafeteria.aplicacao.acesso.service.CadastrarFuncionarioComando;
import com.cafeteria.aplicacao.acesso.service.FuncionarioResumo;
import com.cafeteria.aplicacao.acesso.service.FuncionarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** F14 - Gestao de Funcionarios (acoes do gerente). */
@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {

    private final FuncionarioService funcionarios;

    public FuncionarioController(FuncionarioService funcionarios) {
        this.funcionarios = funcionarios;
    }

    @GetMapping
    public List<FuncionarioResumo> listar() {
        return funcionarios.listar();
    }

    @GetMapping("/{matricula}")
    public FuncionarioResumo buscar(@PathVariable String matricula) {
        return funcionarios.buscar(matricula);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FuncionarioResumo cadastrar(@RequestBody CadastrarFuncionarioRequest request) {
        return funcionarios.cadastrar(new CadastrarFuncionarioComando(
                request.matricula(), request.nome(), request.perfil(), request.senha()));
    }

    @PutMapping("/{matricula}/perfil")
    public FuncionarioResumo alterarPerfil(@PathVariable String matricula, @RequestBody PerfilRequest request) {
        return funcionarios.alterarPerfil(matricula, request.perfil());
    }

    @PutMapping("/{matricula}/nome")
    public FuncionarioResumo alterarNome(@PathVariable String matricula, @RequestBody NomeRequest request) {
        return funcionarios.alterarNome(matricula, request.nome());
    }

    @PostMapping("/{matricula}/inativar")
    public FuncionarioResumo inativar(@PathVariable String matricula) {
        return funcionarios.inativar(matricula);
    }

    @PostMapping("/{matricula}/reativar")
    public FuncionarioResumo reativar(@PathVariable String matricula) {
        return funcionarios.reativar(matricula);
    }

    public record CadastrarFuncionarioRequest(String matricula, String nome, PerfilAcesso perfil, String senha) {
    }

    public record PerfilRequest(PerfilAcesso perfil) {
    }

    public record NomeRequest(String nome) {
    }
}
