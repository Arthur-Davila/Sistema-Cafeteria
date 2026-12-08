package com.cafeteria.infraestrutura.assinatura.persistence;

import com.cafeteria.aplicacao.assinatura.port.FeriadoAssinaturaRepository;
import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class FeriadoAssinaturaRepositoryAdapter implements FeriadoAssinaturaRepository {
    private final SpringDataFeriadoAssinaturaRepository repository;

    public FeriadoAssinaturaRepositoryAdapter(SpringDataFeriadoAssinaturaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<FeriadoAssinatura> listar() {
        return repository.findAll();
    }

    @Override
    public boolean existeNaData(LocalDate data) {
        return repository.existsByData(data);
    }

    @Override
    public Optional<FeriadoAssinatura> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public FeriadoAssinatura salvar(FeriadoAssinatura feriado) {
        return repository.save(feriado);
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
