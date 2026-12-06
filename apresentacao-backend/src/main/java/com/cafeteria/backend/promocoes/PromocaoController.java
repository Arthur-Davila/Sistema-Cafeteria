package com.cafeteria.backend.promocoes;

import com.cafeteria.aplicacao.promocoes.model.ResultadoCarrinho;
import com.cafeteria.aplicacao.promocoes.service.PromocaoService;
import com.cafeteria.promocoes.domain.model.Campanha;
import com.cafeteria.promocoes.domain.model.Cupom;
import com.cafeteria.promocoes.domain.model.ModalidadeDesconto;
import com.cafeteria.promocoes.domain.model.TipoCupom;
import com.cafeteria.promocoes.domain.model.TipoPromocao;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/promocoes")
public class PromocaoController {
    private final PromocaoService service;

    public PromocaoController(PromocaoService service) {
        this.service = service;
    }

    @PostMapping("/campanhas")
    @ResponseStatus(HttpStatus.CREATED)
    public Campanha criarCampanha(@RequestBody CampanhaRequest request) {
        return service.criarCampanha(
                request.nome(), request.tipo(), request.modalidade(),
                request.inicio(), request.fim(), request.percentual(), request.valorDesconto(),
                request.produtosElegiveis(), request.produtoGatilhoId(), request.produtoAlvoId(),
                request.categoriaGatilho(), request.categoriaAlvo(),
                request.horaInicio(), request.horaFim());
    }

    @GetMapping("/campanhas")
    public List<Campanha> listarCampanhas() {
        return service.listarCampanhas();
    }

    @PostMapping("/campanhas/{id}/ativacao")
    public Campanha ativar(@PathVariable Long id) {
        return service.ativarCampanha(id);
    }

    @PostMapping("/campanhas/{id}/pausa")
    public Campanha pausar(@PathVariable Long id) {
        return service.pausarCampanha(id);
    }

    @PostMapping("/campanhas/{id}/encerramento")
    public Campanha encerrar(@PathVariable Long id) {
        return service.encerrarCampanha(id);
    }

    @PostMapping("/cupons")
    @ResponseStatus(HttpStatus.CREATED)
    public Cupom criarCupom(@RequestBody CupomRequest request) {
        return service.criarCupom(request.codigo(), request.tipo(), request.valor(),
                request.valorMinimo(), request.inicio(), request.fim(), request.limiteUsos());
    }

    @GetMapping("/cupons")
    public List<Cupom> listarCupons() {
        return service.listarCupons();
    }

    @PostMapping("/cupons/{id}/ativacao")
    public Cupom ativarCupom(@PathVariable Long id) {
        return service.ativarCupom(id);
    }

    @PostMapping("/cupons/{id}/pausa")
    public Cupom pausarCupom(@PathVariable Long id) {
        return service.pausarCupom(id);
    }

    @PostMapping("/cupons/{id}/encerramento")
    public Cupom encerrarCupom(@PathVariable Long id) {
        return service.encerrarCupom(id);
    }

    @PostMapping("/carrinhos")
    @ResponseStatus(HttpStatus.CREATED)
    public String criarCarrinho(@RequestBody CarrinhoRequest request) {
        return service.criarCarrinho(request.id(), request.cpf()).getId();
    }

    @PostMapping("/carrinhos/{id}/itens")
    public ResultadoCarrinho substituirItens(
            @PathVariable String id, @RequestBody ItensRequest request) {
        List<PromocaoService.ItemCarrinhoRequest> itens = request.itens().stream()
                .map(item -> new PromocaoService.ItemCarrinhoRequest(
                        item.produtoId(), item.nome(), item.categoria(),
                        item.precoUnitario(), item.quantidade()))
                .toList();
        service.substituirItens(id, itens);
        return service.calcular(id);
    }

    @GetMapping("/carrinhos/{id}")
    public ResultadoCarrinho calcular(@PathVariable String id) {
        return service.calcular(id);
    }

    @PostMapping("/carrinhos/{id}/cupom")
    public ResultadoCarrinho aplicarCupom(
            @PathVariable String id, @RequestBody CupomAplicacaoRequest request) {
        return service.aplicarCupom(id, request.codigo());
    }

    @PostMapping("/carrinhos/{id}/finalizacao")
    public ResultadoCarrinho finalizar(@PathVariable String id) {
        return service.finalizar(id);
    }

    @PatchMapping("/ocupacao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizarOcupacao(@RequestBody OcupacaoRequest request) {
        service.atualizarOcupacao(request.comandasAbertas(), request.capacidade());
    }

    public record CampanhaRequest(
            String nome, TipoPromocao tipo, ModalidadeDesconto modalidade,
            LocalDate inicio, LocalDate fim, BigDecimal percentual, BigDecimal valorDesconto,
            Set<Long> produtosElegiveis, Long produtoGatilhoId, Long produtoAlvoId,
            String categoriaGatilho, String categoriaAlvo,
            LocalTime horaInicio, LocalTime horaFim) {
    }
    public record CupomRequest(
            String codigo, TipoCupom tipo, BigDecimal valor, BigDecimal valorMinimo,
            LocalDate inicio, LocalDate fim, Integer limiteUsos) {
    }
    public record CarrinhoRequest(String id, String cpf) {
    }
    public record ItensRequest(List<ItemRequest> itens) {
    }
    public record ItemRequest(
            Long produtoId, String nome, String categoria, BigDecimal precoUnitario, int quantidade) {
    }
    public record CupomAplicacaoRequest(String codigo) {
    }
    public record OcupacaoRequest(int comandasAbertas, int capacidade) {
    }
}
