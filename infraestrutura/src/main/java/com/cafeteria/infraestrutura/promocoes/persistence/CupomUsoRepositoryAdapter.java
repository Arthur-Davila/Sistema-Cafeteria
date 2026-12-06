package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.aplicacao.promocoes.port.CupomUsoRepository;
import com.cafeteria.promocoes.domain.model.CupomUso;
import org.springframework.stereotype.Repository;

@Repository
public class CupomUsoRepositoryAdapter implements CupomUsoRepository {
    private final SpringDataCupomUsoRepository repository;
    public CupomUsoRepositoryAdapter(SpringDataCupomUsoRepository repository) { this.repository = repository; }
    @Override public boolean existeUso(Long cupomId, String cpf) {
        return repository.existsByCupomIdAndCpf(cupomId, cpf.replaceAll("\\D", ""));
    }
    @Override public CupomUso salvar(CupomUso uso) { return repository.save(uso); }
}
