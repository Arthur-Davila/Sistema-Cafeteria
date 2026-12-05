package com.cafeteria.aplicacao.acesso.port;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;

import java.util.List;
import java.util.Optional;

/** Porta de saida: a infraestrutura (JPA) implementa. */
public interface FuncionarioRepository {

    boolean existePorMatricula(Matricula matricula);

    Optional<Funcionario> buscarPorMatricula(Matricula matricula);

    List<Funcionario> listar();

    boolean existeGerenteAtivo();

    void salvar(Funcionario funcionario);
}
