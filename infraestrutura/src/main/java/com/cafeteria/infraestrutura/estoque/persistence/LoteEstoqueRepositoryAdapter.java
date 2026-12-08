package com.cafeteria.infraestrutura.estoque.persistence;

import com.cafeteria.estoque.domain.repository.LoteEstoqueRepository;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class LoteEstoqueRepositoryAdapter implements LoteEstoqueRepository {
    private final SpringDataLoteEstoqueRepository repository;

    public LoteEstoqueRepositoryAdapter(SpringDataLoteEstoqueRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorCodigo(String codigoLote) {
        return repository.existsById(Objects.requireNonNull(codigoLote, "codigoLote"));
    }

    @Override
    public Optional<LoteEstoque> buscarPorCodigo(String codigoLote) {
        Optional<LoteEstoqueEntity> entidade = repository.findById(
                Objects.requireNonNull(codigoLote, "codigoLote"));
        return entidade.isPresent()
                ? Optional.of(entidade.get().paraDominio())
                : Optional.empty();
    }

    @Override
    public List<LoteEstoque> buscarPorCodigoInsumo(String codigoInsumo) {
        return converter(repository.findAllByCodigoInsumo(
                Objects.requireNonNull(codigoInsumo, "codigoInsumo")));
    }

    @Override
    public List<LoteEstoque> buscarDisponiveisParaConsumo(String codigoInsumo, LocalDate hoje) {
        return converter(repository.buscarDisponiveisParaConsumo(
                Objects.requireNonNull(codigoInsumo, "codigoInsumo"),
                Objects.requireNonNull(hoje, "hoje")));
    }

    @Override
    public List<LoteEstoque> buscarProximosDoVencimento(LocalDate hoje, LocalDate limite) {
        return converter(repository.buscarProximosDoVencimento(
                Objects.requireNonNull(hoje, "hoje"),
                Objects.requireNonNull(limite, "limite")));
    }

    @Override
    public void salvar(LoteEstoque lote) {
        LoteEstoqueEntity entidade = repository.findById(
                        Objects.requireNonNull(lote.getCodigoLote(), "codigoLote"))
                .orElseGet(LoteEstoqueEntity::new);
        entidade.atualizar(lote);
        repository.save(entidade);
    }

    private static List<LoteEstoque> converter(List<LoteEstoqueEntity> entidades) {
        List<LoteEstoque> lotes = new ArrayList<>(entidades.size());
        for (LoteEstoqueEntity entidade : entidades) {
            lotes.add(entidade.paraDominio());
        }
        return lotes;
    }
}
