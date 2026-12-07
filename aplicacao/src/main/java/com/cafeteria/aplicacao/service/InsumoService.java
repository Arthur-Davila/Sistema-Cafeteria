package com.cafeteria.aplicacao.service;

import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.infraestrutura.persistence.InsumoRepository;
import com.cafeteria.infraestrutura.persistence.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final ProdutoRepository produtoRepository;

    public InsumoService(InsumoRepository insumoRepository, ProdutoRepository produtoRepository) {
        this.insumoRepository = insumoRepository;
        this.produtoRepository = produtoRepository;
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

        insumoExistente.atualizarDados(
                insumoAtualizado.getNome(),
                insumoAtualizado.getUnidadeMedida(),
                insumoAtualizado.getQuantidadeEstoque(),
                insumoAtualizado.getQuantidadeMinima()
        );

        return insumoRepository.save(insumoExistente);
    }

    // F15.3 / RN3: Inativar insumo sem perder histórico
    @Transactional
    public Insumo inativar(Long id) {
        Insumo insumo = buscarPorId(id);
        insumo.inativar();
        return insumoRepository.save(insumo);
    }

    // RN3: Bloqueia exclusão se constar em ficha técnica ou possuir saldo movimentado
    @Transactional
    public void deletar(Long id) {
        Insumo insumo = buscarPorId(id);
        if (produtoRepository.existsInsumoEmFichaTecnica(id)) {
            throw new IllegalStateException("RN3: Insumo vinculado a ficha técnica não pode ser excluído, apenas inativado.");
        }
        if (insumo.getQuantidadeEstoque() != null && insumo.getQuantidadeEstoque().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("RN3: Insumo com movimentação/saldo em estoque não pode ser excluído, apenas inativado.");
        }
        insumoRepository.delete(insumo);
    }

    private void validarRegras(Insumo insumo, Long idAtual) {
        boolean nomeJaExiste = insumoRepository.existsByNome(insumo.getNome());
        if (nomeJaExiste && (idAtual == null || !buscarPorId(idAtual).getNome().equalsIgnoreCase(insumo.getNome()))) {
            throw new IllegalArgumentException("RN2: Já existe um insumo com o nome: " + insumo.getNome());
        }

        if (insumo.getQuantidadeEstoque() != null && insumo.getQuantidadeEstoque().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: O saldo em estoque não pode ser negativo.");
        }

        if (insumo.getQuantidadeMinima() == null || insumo.getQuantidadeMinima().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("RN1: A quantidade mínima é obrigatória e não pode ser negativa.");
        }

        if (insumo.getUnidadeMedida() == null) {
            throw new IllegalArgumentException("RN2: A unidade de medida é obrigatória.");
        }
    }
}