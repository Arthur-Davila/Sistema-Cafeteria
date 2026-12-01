package com.cafeteria.aplicacao.service;

import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.infraestrutura.persistence.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;

    public InsumoService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    @Transactional
    public Insumo cadastrar(Insumo insumo) {
        validarRegras(insumo, null);
        return insumoRepository.save(insumo);
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.findAll();
    }

    public Insumo buscarPorId(Long id) {
        return insumoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Insumo não encontrado com o ID: " + id));
    }

    @Transactional
    public Insumo atualizar(Long id, Insumo insumoAtualizado) {
        Insumo insumoExistente = buscarPorId(id);
        validarRegras(insumoAtualizado, id);

        insumoExistente.setNome(insumoAtualizado.getNome());
        insumoExistente.setUnidadeMedida(insumoAtualizado.getUnidadeMedida());
        insumoExistente.setQuantidadeEstoque(insumoAtualizado.getQuantidadeEstoque());
        insumoExistente.setQuantidadeMinima(insumoAtualizado.getQuantidadeMinima());

        return insumoRepository.save(insumoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Insumo insumo = buscarPorId(id);
        insumoRepository.delete(insumo);
    }

    private void validarRegras(Insumo insumo, Long idAtual) {
        // RN1: Unicidade de nome
        boolean nomeJaExiste = insumoRepository.existsByNome(insumo.getNome());
        if (nomeJaExiste && (idAtual == null || !buscarPorId(idAtual).getNome().equals(insumo.getNome()))) {
            throw new IllegalArgumentException("Já existe um insumo com o nome: " + insumo.getNome());
        }

        // RN2: Estoque mínimo obrigatório e não pode ser negativo
        if (insumo.getQuantidadeMinima() == null || insumo.getQuantidadeMinima().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("A quantidade mínima é obrigatória e não pode ser negativa.");
        }

        // RN3: Unidade de medida obrigatória
        if (insumo.getUnidadeMedida() == null) {
            throw new IllegalArgumentException("A unidade de medida é obrigatória.");
        }
    }
}
