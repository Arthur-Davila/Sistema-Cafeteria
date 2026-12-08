package com.cafeteria.aplicacao.acesso.service;

import com.cafeteria.acesso.domain.model.CodificadorSenha;
import com.cafeteria.acesso.domain.model.CredenciaisInvalidasException;
import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.FuncionarioNaoEncontradoException;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.acesso.domain.model.PerfilAcesso;
import com.cafeteria.aplicacao.acesso.port.FuncionarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/** Casos de uso do F14 - Gestao de Funcionarios e login. */
@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarios;
    private final CodificadorSenha codificador;
    private final CadastroFuncionario cadastro;

    public FuncionarioService(FuncionarioRepository funcionarios, CodificadorSenha codificador) {
        this.funcionarios = Objects.requireNonNull(funcionarios, "funcionarios");
        this.codificador = Objects.requireNonNull(codificador, "codificador");
        this.cadastro = new CadastroFuncionario(funcionarios, codificador);
    }

    /** F14.1 */
    @Transactional
    public FuncionarioResumo cadastrar(CadastrarFuncionarioComando comando) {
        return FuncionarioResumo.de(cadastro.cadastrar(comando));
    }

    /** F14.2 */
    @Transactional
    public FuncionarioResumo alterarPerfil(String matricula, PerfilAcesso novoPerfil) {
        Funcionario funcionario = obter(matricula);
        if (funcionario.isGerente() && novoPerfil != PerfilAcesso.GERENTE) {
            exigirOutroGerenteAtivo(funcionario);
        }
        funcionario.alterarPerfil(novoPerfil);
        funcionarios.salvar(funcionario);
        return FuncionarioResumo.de(funcionario);
    }

    @Transactional
    public FuncionarioResumo alterarNome(String matricula, String novoNome) {
        Funcionario funcionario = obter(matricula);
        funcionario.alterarNome(novoNome);
        funcionarios.salvar(funcionario);
        return FuncionarioResumo.de(funcionario);
    }

    /** F14.3 - O sistema nunca fica sem gerente ativo. */
    @Transactional
    public FuncionarioResumo inativar(String matricula) {
        Funcionario funcionario = obter(matricula);
        if (funcionario.isGerente()) {
            exigirOutroGerenteAtivo(funcionario);
        }
        funcionario.inativar();
        funcionarios.salvar(funcionario);
        return FuncionarioResumo.de(funcionario);
    }

    @Transactional
    public FuncionarioResumo reativar(String matricula) {
        Funcionario funcionario = obter(matricula);
        funcionario.reativar();
        funcionarios.salvar(funcionario);
        return FuncionarioResumo.de(funcionario);
    }

    /** F14.4 - Login com matricula e senha. */
    @Transactional(readOnly = true)
    public FuncionarioAutenticado autenticar(String matricula, String senha) {
        Funcionario funcionario;
        try {
            funcionario = funcionarios.buscarPorMatricula(new Matricula(matricula))
                    .orElseThrow(CredenciaisInvalidasException::new);
        } catch (IllegalArgumentException matriculaMalFormada) {
            throw new CredenciaisInvalidasException();
        }
        if (!funcionario.autenticar(senha, codificador)) {
            throw new CredenciaisInvalidasException();
        }
        return FuncionarioAutenticado.de(funcionario);
    }

    /** F14.5 */
    @Transactional
    public void alterarSenha(String matricula, String senhaAtual, String novaSenha) {
        Funcionario funcionario = obter(matricula);
        funcionario.alterarSenha(senhaAtual, novaSenha, codificador);
        funcionarios.salvar(funcionario);
    }

    @Transactional(readOnly = true)
    public List<FuncionarioResumo> listar() {
        return funcionarios.listar().stream().map(FuncionarioResumo::de).toList();
    }

    @Transactional(readOnly = true)
    public FuncionarioResumo buscar(String matricula) {
        return FuncionarioResumo.de(obter(matricula));
    }

    /** Usado na carga inicial: cria o primeiro gerente se o banco estiver vazio. */
    @Transactional
    public boolean garantirGerenteInicial(String matricula, String nome, String senha) {
        if (funcionarios.existeGerenteAtivo()) {
            return false;
        }
        Matricula mat = new Matricula(matricula);
        if (funcionarios.existePorMatricula(mat)) {
            Funcionario existente = obter(matricula);
            existente.alterarPerfil(PerfilAcesso.GERENTE);
            existente.reativar();
            funcionarios.salvar(existente);
            return true;
        }
        cadastro.cadastrar(new CadastrarFuncionarioComando(matricula, nome, PerfilAcesso.GERENTE, senha));
        return true;
    }

    private void exigirOutroGerenteAtivo(Funcionario gerente) {
        long outrosGerentes = funcionarios.listar().stream()
                .filter(f -> f.isAtivo() && f.isGerente())
                .filter(f -> !f.getMatricula().equals(gerente.getMatricula()))
                .count();
        if (outrosGerentes == 0) {
            throw new IllegalStateException("o sistema precisa de pelo menos um gerente ativo");
        }
    }

    private Funcionario obter(String matricula) {
        return funcionarios.buscarPorMatricula(new Matricula(matricula))
                .orElseThrow(() -> new FuncionarioNaoEncontradoException(matricula));
    }
}
