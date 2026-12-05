package com.cafeteria.aplicacao.acesso.service;

import com.cafeteria.acesso.domain.model.PerfilAcesso;

public record CadastrarFuncionarioComando(String matricula, String nome, PerfilAcesso perfil, String senha) {
}
