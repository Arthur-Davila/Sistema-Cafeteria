package com.cafeteria.aplicacao.acesso.service;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.PerfilAcesso;

/** Dados de listagem do funcionario, sem a senha. */
public record FuncionarioResumo(String matricula, String nome, PerfilAcesso perfil, boolean ativo) {

    public static FuncionarioResumo de(Funcionario funcionario) {
        return new FuncionarioResumo(funcionario.getMatricula().valor(), funcionario.getNome(),
                funcionario.getPerfil(), funcionario.isAtivo());
    }
}
