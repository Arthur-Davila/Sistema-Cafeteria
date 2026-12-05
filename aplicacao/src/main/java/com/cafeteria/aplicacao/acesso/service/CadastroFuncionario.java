package com.cafeteria.aplicacao.acesso.service;

import com.cafeteria.acesso.domain.model.CodificadorSenha;
import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.acesso.domain.model.MatriculaDuplicadaException;
import com.cafeteria.aplicacao.acesso.port.FuncionarioRepository;
import com.cafeteria.aplicacao.cadastro.CadastroTemplate;

/** Template Method aplicado ao F14: preenche os passos do cadastro de funcionario. */
class CadastroFuncionario extends CadastroTemplate<CadastrarFuncionarioComando, Funcionario> {

    private final FuncionarioRepository funcionarios;
    private final CodificadorSenha codificador;

    CadastroFuncionario(FuncionarioRepository funcionarios, CodificadorSenha codificador) {
        this.funcionarios = funcionarios;
        this.codificador = codificador;
    }

    @Override
    protected void validar(CadastrarFuncionarioComando comando) {
        Funcionario.validarSenha(comando.senha()); // RN3, antes de ir ao banco
    }

    @Override
    protected void verificarUnicidade(CadastrarFuncionarioComando comando) {
        Matricula matricula = new Matricula(comando.matricula());
        if (funcionarios.existePorMatricula(matricula)) { // RN1
            throw new MatriculaDuplicadaException(matricula);
        }
    }

    @Override
    protected Funcionario criar(CadastrarFuncionarioComando comando) {
        return Funcionario.cadastrar(new Matricula(comando.matricula()), comando.nome(),
                comando.perfil(), comando.senha(), codificador);
    }

    @Override
    protected void salvar(Funcionario novo) {
        funcionarios.salvar(novo);
    }
}
