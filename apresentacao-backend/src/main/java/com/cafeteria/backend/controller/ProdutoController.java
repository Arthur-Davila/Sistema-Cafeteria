package com.cafeteria.backend.controller;

import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class ProdutoController {

    private final CardapioService cardapioService;

    public ProdutoController(CardapioService cardapioService) {
        this.cardapioService = cardapioService;
    }

    public record CategoriaRequest(String nome, String descricao) {}
    public record ItemFichaRequest(Long insumoId, Double quantidade) {}
    public record ProdutoRequest(
            String nome,
            String descricao,
            Double preco,
            Long categoriaId,
            Integer tempoPreparoMinutos,
            List<ItemFichaRequest> fichaTecnica
    ) {}

    // --- CATEGORIAS ---

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return cardapioService.listarCategorias();
    }

    @PostMapping("/categorias")
    public ResponseEntity<Categoria> cadastrarCategoria(@RequestBody CategoriaRequest req) {
        Categoria criada = cardapioService.cadastrarCategoria(req.nome(), req.descricao());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> excluirCategoria(@PathVariable Long id) {
        cardapioService.excluirCategoria(id);
        return ResponseEntity.noContent().build();
    }

    // --- PRODUTOS E CARDÁPIO ---

    @GetMapping("/produtos")
    public List<Produto> listarTodos() {
        return cardapioService.listarTodosProdutos();
    }

    @GetMapping("/cardapio")
    public List<Produto> consultarCardapio(@RequestParam(required = false) Long categoriaId) {
        if (categoriaId != null) {
            return cardapioService.listarCardapioPorCategoria(categoriaId);
        }
        return cardapioService.listarCardapioAtivo();
    }

    @PostMapping("/produtos")
    public ResponseEntity<Produto> cadastrar(@RequestBody ProdutoRequest req) {
        List<ItemFichaTecnica> itens = req.fichaTecnica() == null ? List.of() :
                req.fichaTecnica().stream()
                        .map(i -> new ItemFichaTecnica(i.insumoId(), i.quantidade()))
                        .toList();

        Produto salvo = cardapioService.cadastrarProduto(
                req.nome(), req.descricao(), req.preco(),
                req.categoriaId(), req.tempoPreparoMinutos(), itens
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/produtos/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody ProdutoRequest req) {
        Produto atualizado = cardapioService.editarProduto(
                id, req.nome(), req.descricao(), req.preco(),
                req.categoriaId(), req.tempoPreparoMinutos()
        );
        return ResponseEntity.ok(atualizado);
    }

    @PutMapping("/produtos/{id}/ficha-tecnica")
    public ResponseEntity<Produto> atualizarFichaTecnica(@PathVariable Long id,
                                                         @RequestBody List<ItemFichaRequest> itensReq) {
        List<ItemFichaTecnica> itens = itensReq.stream()
                .map(i -> new ItemFichaTecnica(i.insumoId(), i.quantidade()))
                .toList();
        return ResponseEntity.ok(cardapioService.definirFichaTecnica(id, itens));
    }

    @PatchMapping("/produtos/{id}/ativar")
    public ResponseEntity<Produto> ativar(@PathVariable Long id) {
        return ResponseEntity.ok(cardapioService.ativarProduto(id));
    }

    @PatchMapping("/produtos/{id}/inativar")
    public ResponseEntity<Produto> inativar(@PathVariable Long id) {
        return ResponseEntity.ok(cardapioService.inativarProduto(id));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> tratarRegraNegocio(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", ex.getMessage()));
    }
}