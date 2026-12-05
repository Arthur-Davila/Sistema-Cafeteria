package com.cafeteria.infraestrutura.acesso.persistence;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.acesso.domain.model.PerfilAcesso;
import com.cafeteria.aplicacao.acesso.port.FuncionarioRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador: liga a porta da aplicacao ao Spring Data JPA (arquitetura limpa). */
@Repository
public class FuncionarioRepositoryAdapter implements FuncionarioRepository {

    private final SpringDataFuncionarioRepository repository;

    public FuncionarioRepositoryAdapter(SpringDataFuncionarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorMatricula(Matricula matricula) {
        return repository.existsById(matricula.valor());
    }

    @Override
    public Optional<Funcionario> buscarPorMatricula(Matricula matricula) {
        return repository.findById(matricula.valor()).map(FuncionarioEntity::paraDominio);
    }

    @Override
    public List<Funcionario> listar() {
        return repository.findAllByOrderByNomeAsc().stream().map(FuncionarioEntity::paraDominio).toList();
    }

    @Override
    public boolean existeGerenteAtivo() {
        return repository.existsByPerfilAndAtivoTrue(PerfilAcesso.GERENTE);
    }

    @Override
    public void salvar(Funcionario funcionario) {
        FuncionarioEntity entidade = repository.findById(funcionario.getMatricula().valor())
                .orElseGet(() -> FuncionarioEntity.de(funcionario));
        entidade.atualizar(funcionario);
        repository.save(entidade);
    }
}
