package com.cafeteria.aplicacao.cardapio.service;

import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.cardapio.domain.repository.CategoriaRepository;
import com.cafeteria.cardapio.domain.repository.ProdutoRepository;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.repository.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CardapioService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InsumoRepository insumoRepository;

    public CardapioService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            InsumoRepository insumoRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.insumoRepository = insumoRepository;
    }

    // CATEGORIAS

    @Transactional
    public Categoria cadastrarCategoria(String nome, String descricao) {
        if (nome != null && categoriaRepository.existePorNome(nome.trim())) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria com esse nome.");
        }

        return categoriaRepository.salvar(new Categoria(nome, descricao));
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.listarTodas();
    }

    @Transactional
    public void excluirCategoria(Long categoriaId) {
        Categoria categoria = categoriaRepository.buscarPorId(categoriaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Categoria não encontrada."));

        long produtosVinculados = produtoRepository.contarPorCategoria(categoriaId);

        if (produtosVinculados > 0) {
            throw new IllegalStateException(
                    "RN3: Não é possível excluir a categoria '" +
                    categoria.getNome() +
                    "' pois existem " + produtosVinculados +
                    " produto(s) vinculado(s), ativos ou inativos.");
        }

        categoriaRepository.excluir(categoria);
    }

    // PRODUTOS

    @Transactional
    public Produto cadastrarProduto(
            String nome,
            String descricao,
            Double preco,
            Long categoriaId,
            Integer tempoPreparoMinutos,
            List<ItemFichaTecnica> itensFicha) {

        Categoria categoria = categoriaRepository.buscarPorId(categoriaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Categoria não encontrada."));

        if (nome != null && produtoRepository.existeNomeAtivo(nome.trim())) {
            throw new IllegalArgumentException(
                    "RN1: Já existe um produto ativo com o nome '" +
                    nome.trim() + "'.");
        }

        Produto produto = new Produto(
                nome, descricao, preco, categoria, tempoPreparoMinutos);

        if (itensFicha != null && !itensFicha.isEmpty()) {
            validarInsumosAtivos(itensFicha);
            produto.definirFichaTecnica(itensFicha);
            produto.ativar();
        }

        return produtoRepository.salvar(produto);
    }

    @Transactional
    public Produto editarProduto(
            Long id,
            String nome,
            String descricao,
            Double preco,
            Long categoriaId,
            Integer tempoPreparoMinutos) {

        Produto produto = buscarProdutoPorId(id);

        Categoria categoria = categoriaRepository.buscarPorId(categoriaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Categoria não encontrada."));

        if (Boolean.TRUE.equals(produto.getAtivo())
                && nome != null
                && produtoRepository.existeOutroNomeAtivo(nome.trim(), id)) {
            throw new IllegalArgumentException(
                    "RN1: Já existe outro produto ativo com o nome '" +
                    nome.trim() + "'.");
        }

        produto.editar(
                nome, descricao, preco, categoria, tempoPreparoMinutos);

        return produtoRepository.salvar(produto);
    }

    @Transactional
    public Produto definirFichaTecnica(
            Long produtoId,
            List<ItemFichaTecnica> itens) {

        Produto produto = buscarProdutoPorId(produtoId);

        validarInsumosAtivos(itens);
        produto.definirFichaTecnica(itens);

        return produtoRepository.salvar(produto);
    }

    @Transactional
    public Produto ativarProduto(Long produtoId) {
        Produto produto = buscarProdutoPorId(produtoId);

        if (produtoRepository.existeOutroNomeAtivo(
                produto.getNome(), produtoId)) {
            throw new IllegalArgumentException(
                    "RN1: Já existe outro produto ativo com o nome '" +
                    produto.getNome() + "'.");
        }

        validarInsumosAtivos(produto.getFichaTecnica());

        produto.ativar();

        return produtoRepository.salvar(produto);
    }

    @Transactional
    public Produto inativarProduto(Long produtoId) {
        Produto produto = buscarProdutoPorId(produtoId);

        produto.inativar();

        return produtoRepository.salvar(produto);
    }

    public List<Produto> listarCardapioPorCategoria(Long categoriaId) {
        return produtoRepository.listarAtivosPorCategoria(categoriaId);
    }

    public List<Produto> listarCardapioAtivo() {
        return produtoRepository.listarAtivos();
    }

    public List<Produto> listarTodosProdutos() {
        return produtoRepository.listarTodos();
    }

    public Produto buscarProdutoPorId(Long id) {
        return produtoRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Produto não encontrado."));
    }

    // REGRAS DA FICHA TÉCNICA

    private void validarInsumosAtivos(List<ItemFichaTecnica> itens) {
        if (itens == null) {
            return;
        }

        for (ItemFichaTecnica item : itens) {
            if (item == null) {
                throw new IllegalArgumentException(
                        "A ficha técnica contém um item inválido.");
            }

            Insumo insumo = insumoRepository.buscarPorId(item.getInsumoId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Insumo ID " + item.getInsumoId() +
                                    " não encontrado no estoque."));

            if (!Boolean.TRUE.equals(insumo.getAtivo())) {
                throw new IllegalArgumentException(
                        "O insumo '" + insumo.getNome() +
                        "' está inativo e não pode ser utilizado em uma ficha técnica.");
            }
        }
    }
}