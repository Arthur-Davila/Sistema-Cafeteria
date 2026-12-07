package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PagamentoRepositoryJpa implements PagamentoRepository {

    private final PagamentoJpaRepository jpa;

    public PagamentoRepositoryJpa(PagamentoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Pagamento salvar(Pagamento pagamento) {
        return jpa.save(PagamentoJpa.de(pagamento)).paraDominio();
    }

    @Override
    public Optional<Pagamento> buscarPorPedido(PedidoId pedidoId) {
        return jpa.findByPedidoId(pedidoId.valor()).map(PagamentoJpa::paraDominio);
    }

    @Override
    public List<Pagamento> listarTodos() {
        return jpa.findAll().stream().map(PagamentoJpa::paraDominio).toList();
    }
}
