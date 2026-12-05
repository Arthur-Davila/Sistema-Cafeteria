package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.aplicacao.acesso.port.FuncionarioRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FuncionarioRepositoryEmMemoria implements FuncionarioRepository {

    private final Map<Matricula, Funcionario> dados = new LinkedHashMap<>();

    @Override
    public boolean existePorMatricula(Matricula matricula) {
        return dados.containsKey(matricula);
    }

    @Override
    public Optional<Funcionario> buscarPorMatricula(Matricula matricula) {
        return Optional.ofNullable(dados.get(matricula));
    }

    @Override
    public List<Funcionario> listar() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public boolean existeGerenteAtivo() {
        return dados.values().stream().anyMatch(f -> f.isAtivo() && f.isGerente());
    }

    @Override
    public void salvar(Funcionario funcionario) {
        dados.put(funcionario.getMatricula(), funcionario);
    }
}
