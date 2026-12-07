package com.cafeteria.aplicacao.cardapio.service;

import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.infraestrutura.persistence.CategoriaRepository;
import com.cafeteria.infraestrutura.persistence.InsumoRepository;
import com.cafeteria.infraestrutura.persistence.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CardapioService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InsumoRepository insumoRepository;

    public CardapioService(ProdutoRepository produtoRepository,
                           CategoriaRepository categoriaRepository,
                           InsumoRepository insumoRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.insumoRepository = insumoRepository;
    }

    // --- CATEGORIAS (F12.1, F12.5, RN3) ---

    @Transactional
    public Categoria cadastrarCategoria(String nome, String descricao) {
        if (nome != null && categoriaRepository.existsByNomeIgnoreCase(nome.trim())) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome.");
        }
        return categoriaRepository.save(new Categoria(nome, descricao));
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public void excluirCategoria(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        long produtosAtivos = produtoRepository.countByCategoriaIdAndAtivoTrue(categoriaId);
        if (produtosAtivos > 0) {
            throw new IllegalStateException(
                "RN3: Não é possível excluir a categoria '" + categoria.getNome() +
                "' pois existem " + produtosAtivos + " produto(s) ativo(s) vinculado(s)."
            );
        }
        categoriaRepository.delete(categoria);
    }

    // --- PRODUTOS (F12.2, F12.3, F12.4, F12.6, F12.7) ---

    @Transactional
    public Produto cadastrarProduto(String nome, String descricao, Double preco, Long categoriaId,
                                    Integer tempoPreparoMinutos, List<ItemFichaTecnica> itensFicha) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (nome != null && produtoRepository.existsByNomeIgnoreCaseAndAtivoTrue(nome.trim())) {
            throw new IllegalArgumentException("RN1: Já existe um produto ativo com o nome '" + nome.trim() + "'.");
        }

        Produto produto = new Produto(nome, descricao, preco, categoria, tempoPreparoMinutos);

        if (itensFicha != null && !itensFicha.isEmpty()) {
            validarInsumosExistem(itensFicha);
            produto.definirFichaTecnica(itensFicha);
            produto.ativar();
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto editarProduto(Long id, String nome, String descricao, Double preco,
                                 Long categoriaId, Integer tempoPreparoMinutos) {
        Produto produto = buscarProdutoPorId(id);
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (Boolean.TRUE.equals(produto.getAtivo())
                && nome != null
                && produtoRepository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(nome.trim(), id)) {
            throw new IllegalArgumentException("RN1: Já existe outro produto ativo com o nome '" + nome.trim() + "'.");
        }

        produto.editar(nome, descricao, preco, categoria, tempoPreparoMinutos);
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto definirFichaTecnica(Long produtoId, List<ItemFichaTecnica> itens) {
        Produto produto = buscarProdutoPorId(produtoId);
        validarInsumosExistem(itens);
        produto.definirFichaTecnica(itens);
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto ativarProduto(Long produtoId) {
        Produto produto = buscarProdutoPorId(produtoId);
        if (produtoRepository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(produto.getNome(), produtoId)) {
            throw new IllegalArgumentException("RN1: Já existe um produto ativo com o nome '" + produto.getNome() + "'.");
        }
        produto.ativar();
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto inativarProduto(Long produtoId) {
        Produto produto = buscarProdutoPorId(produtoId);
        produto.inativar();
        return produtoRepository.save(produto);
    }

    public List<Produto> listarCardapioPorCategoria(Long categoriaId) {
        return produtoRepository.findByCategoriaIdAndAtivoTrue(categoriaId);
    }

    public List<Produto> listarCardapioAtivo() {
        return produtoRepository.findByAtivoTrue();
    }

    public List<Produto> listarTodosProdutos() {
        return produtoRepository.findAll();
    }

    public Produto buscarProdutoPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }

    private void validarInsumosExistem(List<ItemFichaTecnica> itens) {
        if (itens == null) return;
        for (ItemFichaTecnica item : itens) {
            if (!insumoRepository.existsById(item.getInsumoId())) {
                throw new IllegalArgumentException("Insumo ID " + item.getInsumoId() + " não encontrado no estoque.");
            }
        }
    }
}