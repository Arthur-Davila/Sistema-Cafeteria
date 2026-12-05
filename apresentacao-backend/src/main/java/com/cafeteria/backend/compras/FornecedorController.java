package com.cafeteria.backend.compras;

import com.cafeteria.aplicacao.compras.service.CadastrarFornecedorComando;
import com.cafeteria.aplicacao.compras.service.FornecedorService;
import com.cafeteria.compras.domain.model.Contato;
import com.cafeteria.compras.domain.model.Fornecedor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** F16 - Gestao de Fornecedores. */
@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedores;

    public FornecedorController(FornecedorService fornecedores) {
        this.fornecedores = fornecedores;
    }

    /** F16.4 - ?busca=texto procura por nome ou CNPJ. */
    @GetMapping
    public List<FornecedorResponse> pesquisar(@RequestParam(name = "busca", required = false) String busca) {
        return fornecedores.pesquisar(busca).stream().map(FornecedorResponse::de).toList();
    }

    @GetMapping("/{id}")
    public FornecedorResponse buscar(@PathVariable String id) {
        return FornecedorResponse.de(fornecedores.obter(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse cadastrar(@RequestBody FornecedorRequest request) {
        return FornecedorResponse.de(fornecedores.cadastrar(new CadastrarFornecedorComando(
                request.cnpj(), request.razaoSocial(), request.prazoEntregaDias(), paraDominio(request.contatos()))));
    }

    @PutMapping("/{id}")
    public FornecedorResponse atualizarDados(@PathVariable String id, @RequestBody DadosRequest request) {
        return FornecedorResponse.de(fornecedores.atualizarDados(id, request.razaoSocial(), request.prazoEntregaDias()));
    }

    @PutMapping("/{id}/contatos")
    public FornecedorResponse atualizarContatos(@PathVariable String id, @RequestBody List<ContatoRequest> contatos) {
        return FornecedorResponse.de(fornecedores.atualizarContatos(id, paraDominio(contatos)));
    }

    @PostMapping("/{id}/inativar")
    public FornecedorResponse inativar(@PathVariable String id) {
        return FornecedorResponse.de(fornecedores.inativar(id));
    }

    @PostMapping("/{id}/reativar")
    public FornecedorResponse reativar(@PathVariable String id) {
        return FornecedorResponse.de(fornecedores.reativar(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        fornecedores.excluir(id);
    }

    public record FornecedorRequest(String cnpj, String razaoSocial, int prazoEntregaDias,
                                    List<ContatoRequest> contatos) {
    }

    /** Recebido como DTO para que erros de validacao do contato voltem com mensagem clara (400). */
    public record ContatoRequest(String nome, String email, String telefone) {
    }

    private static List<Contato> paraDominio(List<ContatoRequest> contatos) {
        return contatos == null ? List.of()
                : contatos.stream().map(c -> new Contato(c.nome(), c.email(), c.telefone())).toList();
    }

    public record DadosRequest(String razaoSocial, int prazoEntregaDias) {
    }

    public record FornecedorResponse(String id, String cnpj, String razaoSocial, int prazoEntregaDias,
                                     List<Contato> contatos, boolean ativo) {
        static FornecedorResponse de(Fornecedor f) {
            return new FornecedorResponse(f.getId(), f.getCnpj().formatado(), f.getRazaoSocial(),
                    f.getPrazoEntregaDias(), f.getContatos(), f.isAtivo());
        }
    }
}
