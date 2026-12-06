package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.aplicacao.promocoes.port.CampanhaRepository;
import com.cafeteria.promocoes.domain.model.Campanha;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CampanhaRepositoryAdapter implements CampanhaRepository {
    private final SpringDataCampanhaRepository repository;
    public CampanhaRepositoryAdapter(SpringDataCampanhaRepository repository) { this.repository = repository; }
    @Override public List<Campanha> listar() { return repository.findAll(); }
    @Override public Optional<Campanha> buscarPorId(Long id) { return repository.findById(id); }
    @Override public Campanha salvar(Campanha campanha) { return repository.save(campanha); }
}
