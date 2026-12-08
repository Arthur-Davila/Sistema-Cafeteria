package com.cafeteria.aplicacao.promocoes.port;

import com.cafeteria.promocoes.domain.model.Carrinho;

import java.util.Optional;

public interface CarrinhoRepository {
    Optional<Carrinho> buscarPorId(String id);
    Carrinho salvar(Carrinho carrinho);
    void excluir(String id);
}
