package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.model.StatusDoCaixa;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CaixaRepositoryJpa implements CaixaRepository {

    private final CaixaJpaRepository jpa;

    public CaixaRepositoryJpa(CaixaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Caixa salvar(Caixa caixa) {
        return jpa.save(CaixaJpa.de(caixa)).paraDominio();
    }

    @Override
    public Optional<Caixa> buscarPorId(CaixaId id) {
        return jpa.findById(id.valor()).map(CaixaJpa::paraDominio);
    }

    @Override
    public Optional<Caixa> buscarAbertoDoOperador(FuncionarioId operadorId) {
        return jpa.findFirstByOperadorIdAndStatus(operadorId.valor(), StatusDoCaixa.ABERTO).map(CaixaJpa::paraDominio);
    }

    @Override
    public List<Caixa> listarTodos() {
        return jpa.findAll().stream().map(CaixaJpa::paraDominio).toList();
    }
}
