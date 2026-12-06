package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.PedidoRecorrenteRepository;
import com.cafeteria.assinatura.domain.model.PedidoRecorrente;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class PedidoRecorrenteRepositoryAdapter implements PedidoRecorrenteRepository {
    private final SpringDataPedidoRecorrenteRepository repository;

    public PedidoRecorrenteRepositoryAdapter(SpringDataPedidoRecorrenteRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existeParaCiclo(Long assinaturaId, LocalDate dataFaturamento) {
        return repository.existsByAssinaturaIdAndDataFaturamento(assinaturaId, dataFaturamento);
    }

    @Override
    public List<PedidoRecorrente> listarPorAssinatura(Long assinaturaId) {
        return repository.findAllByAssinaturaIdOrderByDataGeracaoDesc(assinaturaId);
    }

    @Override
    public PedidoRecorrente salvar(PedidoRecorrente pedido) {
        return repository.save(pedido);
    }
}
