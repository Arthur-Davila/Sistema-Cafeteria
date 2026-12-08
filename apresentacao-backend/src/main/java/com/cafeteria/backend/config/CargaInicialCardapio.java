package com.cafeteria.backend.config;

import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.service.InsumoService;
import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class CargaInicialCardapio implements ApplicationRunner {

    private static final Set<String> PRODUTOS_INICIAIS =
            Set.of("Cappuccino", "Espresso", "Pão de queijo", "Croissant");

    private final CardapioService cardapio;
    private final InsumoService insumos;

    public CargaInicialCardapio(CardapioService cardapio, InsumoService insumos) {
        this.cardapio = cardapio;
        this.insumos = insumos;
    }

    @Override
    public void run(ApplicationArguments args) {
        Set<String> produtosExistentes = new HashSet<>();
        for (Produto produto : cardapio.listarTodosProdutos()) {
            produtosExistentes.add(normalizar(produto.getNome()));
        }

        if (PRODUTOS_INICIAIS.stream()
                .allMatch(nome -> produtosExistentes.contains(normalizar(nome)))) {
            return;
        }

        Map<String, Categoria> categorias = new HashMap<>();
        cardapio.listarCategorias().forEach(categoria ->
                categorias.putIfAbsent(normalizar(categoria.getNome()), categoria));

        Map<String, Insumo> estoque = new HashMap<>();
        insumos.listarTodos().forEach(insumo ->
                estoque.putIfAbsent(normalizar(insumo.getNome()), insumo));

        Categoria bebidas = obterCategoria(categorias, "bebidas", "Bebidas quentes");
        Categoria salgados = obterCategoria(categorias, "salgados", "Salgados e itens de confeitaria");

        Insumo cafe = obterInsumo(estoque, "café em grãos", UnidadeMedida.QUILOGRAMA,
                "10", "2");
        Insumo leite = obterInsumo(estoque, "leite", UnidadeMedida.LITRO,
                "10", "2");
        Insumo massaPaoDeQueijo = obterInsumo(estoque, "massa de pão de queijo", UnidadeMedida.QUILOGRAMA,
                "5", "1");
        Insumo massaCroissant = obterInsumo(estoque, "massa de croissant", UnidadeMedida.QUILOGRAMA,
                "5", "1");

        adicionarSeAusente(produtosExistentes, "Cappuccino", "Café com leite vaporizado",
                12.0, bebidas, 3, List.of(new ItemFichaTecnica(cafe.getId(), 0.018),
                        new ItemFichaTecnica(leite.getId(), 0.150)));
        adicionarSeAusente(produtosExistentes, "Espresso", "Café espresso",
                8.0, bebidas, 2, List.of(new ItemFichaTecnica(cafe.getId(), 0.018)));
        adicionarSeAusente(produtosExistentes, "Pão de queijo", "Pão de queijo assado",
                6.0, salgados, 4, List.of(new ItemFichaTecnica(massaPaoDeQueijo.getId(), 0.080)));
        adicionarSeAusente(produtosExistentes, "Croissant", "Croissant de manteiga",
                10.0, salgados, 2, List.of(new ItemFichaTecnica(massaCroissant.getId(), 0.080)));
    }

    private Categoria obterCategoria(Map<String, Categoria> categorias, String nome, String descricao) {
        return categorias.computeIfAbsent(normalizar(nome),
                chave -> cardapio.cadastrarCategoria(nome, descricao));
    }

    private Insumo obterInsumo(Map<String, Insumo> estoque, String nome, UnidadeMedida unidade,
                               String quantidade, String quantidadeMinima) {
        Insumo insumo = estoque.computeIfAbsent(normalizar(nome), chave ->
                insumos.cadastrar(new Insumo(nome, unidade,
                        new BigDecimal(quantidade), new BigDecimal(quantidadeMinima))));
        if (!Boolean.TRUE.equals(insumo.getAtivo())) {
            throw new IllegalStateException(
                    "O insumo inicial '" + insumo.getNome() + "' está inativo.");
        }
        return insumo;
    }

    private void adicionarSeAusente(Set<String> produtosExistentes, String nome, String descricao,
                                    Double preco, Categoria categoria, Integer tempoPreparoMinutos,
                                    List<ItemFichaTecnica> fichaTecnica) {
        if (produtosExistentes.add(normalizar(nome))) {
            cardapio.cadastrarProduto(nome, descricao, preco, categoria.getId(),
                    tempoPreparoMinutos, fichaTecnica);
        }
    }

    private String normalizar(String nome) {
        return Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

}
