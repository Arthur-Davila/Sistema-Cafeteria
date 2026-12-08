package com.cafeteria.aplicacao.service;

import com.cafeteria.cardapio.domain.repository.ProdutoRepository;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.repository.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final ProdutoRepository produtoRepository;

    public InsumoService(
            InsumoRepository insumoRepository,
            ProdutoRepository produtoRepository) {
        this.insumoRepository = insumoRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Insumo cadastrar(Insumo insumo) {
        validarRegras(insumo, null);
        return insumoRepository.salvar(insumo);
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.listarTodos();
    }

    public Insumo buscarPorId(Long id) {
        return insumoRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Insumo não encontrado com o ID: " + id));
    }

    @Transactional
    public Insumo atualizar(Long id, Insumo insumoAtualizado) {
        Insumo insumoExistente = buscarPorId(id);
        validarRegras(insumoAtualizado, id);

        insumoExistente.atualizarDados(
                insumoAtualizado.getNome(),
                insumoAtualizado.getUnidadeMedida(),
                insumoAtualizado.getQuantidadeEstoque(),
                insumoAtualizado.getQuantidadeMinima()
        );

        return insumoRepository.salvar(insumoExistente);
    }

    // F15.3 / RN3: Inativar sem perder histórico.
    @Transactional
    public Insumo inativar(Long id) {
        Insumo insumo = buscarPorId(id);
        insumo.inativar();
        return insumoRepository.salvar(insumo);
    }

    @Transactional
    public Insumo ativar(Long id) {
        Insumo insumo = buscarPorId(id);
        insumo.ativar();
        return insumoRepository.salvar(insumo);
    }

    // RN3: Proteger insumos utilizados por produtos ou com saldo positivo.
    @Transactional
    public void deletar(Long id) {
        Insumo insumo = buscarPorId(id);

        if (produtoRepository.existeInsumoEmFichaTecnica(id)) {
            throw new IllegalStateException(
                    "RN3: Insumo vinculado a ficha técnica não pode ser excluído, apenas inativado.");
        }

        if (insumo.getQuantidadeEstoque() != null
                && insumo.getQuantidadeEstoque().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException(
                    "RN3: Insumo com saldo positivo em estoque não pode ser excluído, apenas inativado.");
        }

        insumoRepository.excluir(insumo);
    }

    private void validarRegras(Insumo insumo, Long idAtual) {
        if (insumo == null) {
            throw new IllegalArgumentException("O insumo é obrigatório.");
        }

        // RN1: Saldos não podem ser negativos.
        if (insumo.getQuantidadeEstoque() != null
                && insumo.getQuantidadeEstoque().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "RN1: O saldo em estoque não pode ser negativo.");
        }

        if (insumo.getQuantidadeMinima() == null
                || insumo.getQuantidadeMinima().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "RN1: A quantidade mínima é obrigatória e não pode ser negativa.");
        }

        // RN2: Unidade de medida obrigatória.
        if (insumo.getUnidadeMedida() == null) {
            throw new IllegalArgumentException(
                    "RN2: A unidade de medida é obrigatória.");
        }

        // RN2: Nome único, sem diferenciar maiúsculas de minúsculas.
        boolean nomeJaExiste = insumoRepository.existePorNome(insumo.getNome());

        if (nomeJaExiste) {
            if (idAtual == null) {
                throw new IllegalArgumentException(
                        "RN2: Já existe um insumo com o nome: " + insumo.getNome());
            }

            Insumo insumoExistente = buscarPorId(idAtual);

            if (!insumoExistente.getNome().equalsIgnoreCase(insumo.getNome())) {
                throw new IllegalArgumentException(
                        "RN2: Já existe um insumo com o nome: " + insumo.getNome());
            }
        }
    }
}