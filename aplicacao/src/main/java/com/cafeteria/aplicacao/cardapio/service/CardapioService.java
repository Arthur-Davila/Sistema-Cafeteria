package com.cafeteria.aplicacao.cardapio.service;

import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.infraestrutura.persistence.CategoriaRepository;
import com.cafeteria.infraestrutura.persistence.InsumoRepository;
import com.cafeteria.infraestrutura.persistence.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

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
        Long id = Objects.requireNonNull(categoriaId, "O ID da categoria é obrigatório.");
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        long produtosAtivos = produtoRepository.countByCategoriaIdAndAtivoTrue(id);
        if (produtosAtivos > 0) {
            throw new IllegalStateException(
                "RN3: Não é possível excluir a categoria '" + categoria.getNome() +
                "' pois existem " + produtosAtivos + " produto(s) ativo(s) vinculado(s)."
            );
        }
        categoriaRepository.delete(Objects.requireNonNull(categoria));
    }

    // --- PRODUTOS (F12.2, F12.3, F12.4, F12.6, F12.7) ---

    @Transactional
    public Produto cadastrarProduto(String nome, String descricao, Double preco, Long categoriaId,
                                    Integer tempoPreparoMinutos, List<ItemFichaTecnica> itensFicha) {
        Long idCategoria = Objects.requireNonNull(categoriaId, "O ID da categoria é obrigatório.");
        Categoria categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (nome != null && produtoRepository.existsByNomeIgnoreCaseAndAtivoTrue(nome.trim())) {
            throw new IllegalArgumentException("RN1: Já existe um produto ativo com o nome '" + nome.trim() + "'.");
        }

        Produto produto = new Produto(nome, descricao, preco, categoria, tempoPreparoMinutos);

        if (itensFicha != null && !itensFicha.isEmpty()) {
            validarInsumosExistem(itensFicha);
            produto.definirFichaTecnica(itensFicha);
            if (todosInsumosAcimaDoMinimo(itensFicha)) {
                produto.ativar();
            } else {
                produto.inativar();
            }
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto editarProduto(Long id, String nome, String descricao, Double preco,
                                 Long categoriaId, Integer tempoPreparoMinutos) {
        Long idProduto = Objects.requireNonNull(id, "O ID do produto é obrigatório.");
        Long idCategoria = Objects.requireNonNull(categoriaId, "O ID da categoria é obrigatório.");
        Produto produto = buscarProdutoPorId(idProduto);
        Categoria categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (Boolean.TRUE.equals(produto.getAtivo())
                && nome != null
                && produtoRepository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(nome.trim(), idProduto)) {
            throw new IllegalArgumentException("RN1: Já existe outro produto ativo com o nome '" + nome.trim() + "'.");
        }

        produto.editar(nome, descricao, preco, categoria, tempoPreparoMinutos);
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto definirFichaTecnica(Long produtoId, List<ItemFichaTecnica> itens) {
        Long id = Objects.requireNonNull(produtoId, "O ID do produto é obrigatório.");
        Produto produto = buscarProdutoPorId(id);
        validarInsumosExistem(itens);
        produto.definirFichaTecnica(itens);

        if (itens == null || itens.isEmpty() || !todosInsumosAcimaDoMinimo(itens)) {
            produto.inativar();
        } else if (!produtoRepository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(produto.getNome(), id)) {
            produto.ativar();
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto ativarProduto(Long produtoId) {
        Long id = Objects.requireNonNull(produtoId, "O ID do produto é obrigatório.");
        Produto produto = buscarProdutoPorId(id);
        if (produtoRepository.existsByNomeIgnoreCaseAndAtivoTrueAndIdNot(produto.getNome(), id)) {
            throw new IllegalArgumentException("RN1: Já existe um produto ativo com o nome '" + produto.getNome() + "'.");
        }
        validarDisponibilidadeInsumos(produto.getFichaTecnica());
        produto.ativar();
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto inativarProduto(Long produtoId) {
        Long id = Objects.requireNonNull(produtoId, "O ID do produto é obrigatório.");
        Produto produto = buscarProdutoPorId(id);
        produto.inativar();
        return produtoRepository.save(produto);
    }

    public List<Produto> listarCardapioPorCategoria(Long categoriaId) {
        Long id = Objects.requireNonNull(categoriaId, "O ID da categoria é obrigatório.");
        return produtoRepository.findByCategoriaIdAndAtivoTrue(id);
    }

    public List<Produto> listarCardapioAtivo() {
        return produtoRepository.findByAtivoTrue();
    }

    public List<Produto> listarTodosProdutos() {
        return produtoRepository.findAll();
    }

    public Produto buscarProdutoPorId(Long id) {
        Long idValidado = Objects.requireNonNull(id, "O ID do produto é obrigatório.");
        return produtoRepository.findById(idValidado)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }

    private void validarInsumosExistem(List<ItemFichaTecnica> itens) {
        if (itens == null) {
            return;
        }

        for (ItemFichaTecnica item : itens) {
            if (!insumoRepository.existsById(item.getInsumoId())) {
                throw new IllegalArgumentException("Insumo ID " + item.getInsumoId() + " não encontrado no estoque.");
            }
        }
    }

    private boolean todosInsumosAcimaDoMinimo(List<ItemFichaTecnica> itens) {
        if (itens == null || itens.isEmpty()) {
            return false;
        }
        for (ItemFichaTecnica item : itens) {
            Insumo insumo = insumoRepository.findById(item.getInsumoId()).orElse(null);
            if (insumo == null || !Boolean.TRUE.equals(insumo.getAtivo())) {
                return false;
            }
            if (insumo.getQuantidadeEstoque() == null
                    || insumo.getQuantidadeMinima() == null
                    || insumo.getQuantidadeEstoque().compareTo(insumo.getQuantidadeMinima()) < 0) {
                return false;
            }
        }
        return true;
    }

    private void validarDisponibilidadeInsumos(List<ItemFichaTecnica> itens) {
        if (itens == null) {
            return;
        }
        for (ItemFichaTecnica item : itens) {
            Insumo insumo = insumoRepository.findById(item.getInsumoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Insumo ID " + item.getInsumoId() + " não encontrado no estoque."));

            if (!Boolean.TRUE.equals(insumo.getAtivo())) {
                throw new IllegalStateException(
                        "O insumo '" + insumo.getNome() + "' está inativo e impede a ativação do produto.");
            }

            if (insumo.getQuantidadeEstoque() != null
                    && insumo.getQuantidadeMinima() != null
                    && insumo.getQuantidadeEstoque().compareTo(insumo.getQuantidadeMinima()) < 0) {
                throw new IllegalStateException(
                        "Insumo '" + insumo.getNome() + "' está abaixo do estoque mínimo (" +
                                insumo.getQuantidadeEstoque() + " / mín. " + insumo.getQuantidadeMinima() + ").");
            }
        }
    }
}