package com.cafeteria.aplicacao.compras.service;

import com.cafeteria.compras.domain.model.Contato;

import java.util.List;

public record CadastrarFornecedorComando(String cnpj, String razaoSocial, int prazoEntregaDias,
                                         List<Contato> contatos) {
}
