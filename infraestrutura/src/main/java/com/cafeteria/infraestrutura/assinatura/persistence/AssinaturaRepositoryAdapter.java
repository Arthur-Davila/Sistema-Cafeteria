package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.AssinaturaRepository;
import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.StatusAssinatura;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AssinaturaRepositoryAdapter implements AssinaturaRepository {
    private static final List<StatusAssinatura> PROCESSAVEIS = List.of(
            StatusAssinatura.PENDENTE_PAGAMENTO,
            StatusAssinatura.ATIVA,
            StatusAssinatura.INADIMPLENTE);

    private final SpringDataAssinaturaRepository repository;

    public AssinaturaRepositoryAdapter(SpringDataAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Assinatura> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public boolean existeClienteComAssinaturaEmAndamento(String clienteId) {
        return repository.existsByClienteAtivoId(clienteId);
    }

    @Override
    public List<Assinatura> listar() {
        return repository.findAll();
    }

    @Override
    public List<Assinatura> buscarProcessaveis() {
        return repository.findAllByStatusIn(PROCESSAVEIS);
    }

    @Override
    public List<Assinatura> buscarPausadas() {
        return repository.findAllByStatus(StatusAssinatura.PAUSADA);
    }

    @Override
    public Assinatura salvar(Assinatura assinatura) {
        return repository.save(assinatura);
    }
}
