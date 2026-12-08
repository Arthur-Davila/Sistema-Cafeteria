package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.DescontoEmFolha;
import com.cafeteria.pagamento.domain.model.DescontoId;
import com.cafeteria.pagamento.domain.model.StatusDoDesconto;
import com.cafeteria.pagamento.domain.repository.DescontoEmFolhaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DescontoEmFolhaRepositoryJpa implements DescontoEmFolhaRepository {

    private final DescontoEmFolhaJpaRepository jpa;

    public DescontoEmFolhaRepositoryJpa(DescontoEmFolhaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public DescontoEmFolha salvar(DescontoEmFolha desconto) {
        return jpa.save(DescontoEmFolhaJpa.de(desconto)).paraDominio();
    }

    @Override
    public Optional<DescontoEmFolha> buscarPorId(DescontoId id) {
        return jpa.findById(id.valor()).map(DescontoEmFolhaJpa::paraDominio);
    }

    @Override
    public Optional<DescontoEmFolha> buscarVigenteDoCaixa(CaixaId caixaId) {
        return jpa.findFirstByCaixaIdAndStatusNot(caixaId.valor(), StatusDoDesconto.CANCELADO)
                .map(DescontoEmFolhaJpa::paraDominio);
    }

    @Override
    public List<DescontoEmFolha> listarDoOperador(FuncionarioId operadorId) {
        return jpa.findByOperadorId(operadorId.valor()).stream().map(DescontoEmFolhaJpa::paraDominio).toList();
    }

    @Override
    public List<DescontoEmFolha> listarTodos() {
        return jpa.findAll().stream().map(DescontoEmFolhaJpa::paraDominio).toList();
    }
}
