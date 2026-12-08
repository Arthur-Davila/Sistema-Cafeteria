package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.estoque.domain.repository.LoteEstoqueRepository;
import com.cafeteria.estoque.domain.model.LoteEstoque;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Estoque em memoria, para conferir que o recebimento da compra cria os lotes (F10 RN1). */
public class LoteEstoqueRepositoryEmMemoria implements LoteEstoqueRepository {

    private final Map<String, LoteEstoque> dados = new LinkedHashMap<>();

    @Override
    public boolean existePorCodigo(String codigoLote) {
        return dados.containsKey(codigoLote);
    }

    @Override
    public Optional<LoteEstoque> buscarPorCodigo(String codigoLote) {
        return Optional.ofNullable(dados.get(codigoLote));
    }

    @Override
    public List<LoteEstoque> buscarPorCodigoInsumo(String codigoInsumo) {
        return dados.values().stream().filter(l -> l.getInsumo().getCodigo().equals(codigoInsumo)).toList();
    }

    @Override
    public List<LoteEstoque> buscarDisponiveisParaConsumo(String codigoInsumo, LocalDate hoje) {
        return buscarPorCodigoInsumo(codigoInsumo).stream()
                .filter(l -> l.getQuantidadeDisponivel().signum() > 0 && !l.getDataValidade().isBefore(hoje))
                .toList();
    }

    @Override
    public List<LoteEstoque> buscarProximosDoVencimento(LocalDate hoje, LocalDate limite) {
        return dados.values().stream()
                .filter(l -> !l.getDataValidade().isBefore(hoje) && !l.getDataValidade().isAfter(limite))
                .toList();
    }

    @Override
    public void salvar(LoteEstoque lote) {
        dados.put(lote.getCodigoLote(), lote);
    }

    public List<LoteEstoque> todos() {
        return new ArrayList<>(dados.values());
    }
}
