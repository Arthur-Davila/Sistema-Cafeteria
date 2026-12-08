package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.aplicacao.promocoes.port.CupomRepository;
import com.cafeteria.promocoes.domain.model.Cupom;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CupomRepositoryAdapter implements CupomRepository {
    private final SpringDataCupomRepository repository;
    public CupomRepositoryAdapter(SpringDataCupomRepository repository) { this.repository = repository; }
    @Override public List<Cupom> listar() { return repository.findAll(); }
    @Override public Optional<Cupom> buscarPorId(Long id) { return repository.findById(id); }
    @Override public Optional<Cupom> buscarPorCodigo(String codigo) { return repository.findByCodigoIgnoreCase(codigo); }
    @Override public Cupom salvar(Cupom cupom) { return repository.save(cupom); }
}
