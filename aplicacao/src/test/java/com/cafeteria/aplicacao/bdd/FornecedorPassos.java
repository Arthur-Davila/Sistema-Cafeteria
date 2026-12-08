package com.cafeteria.aplicacao.bdd;

import com.cafeteria.aplicacao.bdd.suporte.Mundo;
import com.cafeteria.aplicacao.compras.service.CadastrarFornecedorComando;
import com.cafeteria.aplicacao.compras.service.ItemOrdemCompraComando;
import com.cafeteria.compras.domain.model.Contato;
import com.cafeteria.compras.domain.model.Fornecedor;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Passos do F16 - Gestao de Fornecedores. */
public class FornecedorPassos {

    private List<Fornecedor> resultadoBusca;

    private Mundo mundo() {
        return Mundo.atual();
    }

    private Fornecedor fornecedor(String razaoSocial) {
        return mundo().fornecedores.buscarPorRazaoSocial(razaoSocial).orElseThrow();
    }

    @Dado("que existe o fornecedor {string} com CNPJ {string}")
    public void existeFornecedor(String razaoSocial, String cnpj) {
        mundo().fornecedorService.cadastrar(new CadastrarFornecedorComando(cnpj, razaoSocial, 3,
                List.of(new Contato("Contato", "contato@fornecedor.com", null))));
    }

    @Dado("que existe uma ordem de compra para {string}")
    public void existeOrdem(String razaoSocial) {
        mundo().ordemCompraService.criarRascunho(fornecedor(razaoSocial).getId(),
                List.of(new ItemOrdemCompraComando("CAFE", "Cafe", "GRAMA", BigDecimal.TEN, BigDecimal.ONE)), "G001");
    }

    @Quando("o gerente cadastra o fornecedor {string} com CNPJ {string} e o contato {string} {string}")
    public void cadastra(String razaoSocial, String cnpj, String nomeContato, String email) {
        mundo().tentar(() -> mundo().fornecedorService.cadastrar(new CadastrarFornecedorComando(
                cnpj, razaoSocial, 3, List.of(new Contato(nomeContato, email, null)))));
    }

    @Quando("o gerente cadastra o fornecedor {string} com CNPJ {string} sem contatos")
    public void cadastraSemContato(String razaoSocial, String cnpj) {
        mundo().tentar(() -> mundo().fornecedorService.cadastrar(
                new CadastrarFornecedorComando(cnpj, razaoSocial, 3, List.of())));
    }

    @Quando("o gerente troca os contatos de {string} pelo contato {string} {string}")
    public void trocaContatos(String razaoSocial, String nome, String email) {
        mundo().tentar(() -> mundo().fornecedorService.atualizarContatos(
                fornecedor(razaoSocial).getId(), List.of(new Contato(nome, email, null))));
    }

    @Quando("o gerente busca fornecedores por {string}")
    public void busca(String termo) {
        resultadoBusca = mundo().fornecedorService.pesquisar(termo);
    }

    @Quando("o gerente exclui o fornecedor {string}")
    public void exclui(String razaoSocial) {
        String id = fornecedor(razaoSocial).getId();
        mundo().tentar(() -> mundo().fornecedorService.excluir(id));
    }

    @Quando("o gerente inativa o fornecedor {string}")
    public void inativa(String razaoSocial) {
        mundo().tentar(() -> mundo().fornecedorService.inativar(fornecedor(razaoSocial).getId()));
    }

    @Entao("o fornecedor {string} deve estar ativo com CNPJ {string}")
    public void deveEstarAtivo(String razaoSocial, String cnpj) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        Fornecedor f = fornecedor(razaoSocial);
        assertTrue(f.isAtivo());
        assertEquals(cnpj, f.getCnpj().formatado());
    }

    @Entao("o fornecedor {string} deve estar inativo")
    public void deveEstarInativo(String razaoSocial) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        assertFalse(fornecedor(razaoSocial).isAtivo());
    }

    @Entao("o contato principal de {string} deve ser {string}")
    public void contatoPrincipal(String razaoSocial, String nome) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        assertEquals(nome, fornecedor(razaoSocial).getContatos().get(0).nome());
    }

    @Entao("deve encontrar apenas {string}")
    public void deveEncontrar(String razaoSocial) {
        assertEquals(List.of(razaoSocial), resultadoBusca.stream().map(Fornecedor::getRazaoSocial).toList());
    }

    @Entao("o fornecedor {string} não deve mais existir")
    public void naoExiste(String razaoSocial) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        assertTrue(mundo().fornecedores.buscarPorRazaoSocial(razaoSocial).isEmpty());
    }
}
