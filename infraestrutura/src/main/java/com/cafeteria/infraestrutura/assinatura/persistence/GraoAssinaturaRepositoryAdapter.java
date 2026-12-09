package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.GraoAssinaturaRepository;
import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class GraoAssinaturaRepositoryAdapter implements GraoAssinaturaRepository {
    private final SpringDataGraoAssinaturaRepository repository;

    public GraoAssinaturaRepositoryAdapter(SpringDataGraoAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<GraoAssinatura> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<GraoAssinatura> listar() {
        return repository.findAll();
    }

    @Override
    public List<GraoAssinatura> buscarDisponiveisPorTorra(TorraCafe torra) {
        return repository.findAllByTorraAndEstoqueUnidadesGreaterThanAndAtivoTrueOrderByNomeAsc(torra, 0);
    }

    @Override
    public GraoAssinatura salvar(GraoAssinatura grao) {
        return repository.save(grao);
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
