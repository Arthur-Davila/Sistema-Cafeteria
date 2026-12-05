package com.cafeteria.aplicacao.acesso.service;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.PerfilAcesso;

/** O que a tela precisa saber de quem entrou. Nunca expoe a senha. */
public record FuncionarioAutenticado(String matricula, String nome, PerfilAcesso perfil) {

    public static FuncionarioAutenticado de(Funcionario funcionario) {
        return new FuncionarioAutenticado(
                funcionario.getMatricula().valor(), funcionario.getNome(), funcionario.getPerfil());
    }
}
