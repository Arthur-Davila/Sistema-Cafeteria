package com.cafeteria.aplicacao.compras.port;

import com.cafeteria.compras.domain.model.Cnpj;
import com.cafeteria.compras.domain.model.Fornecedor;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository {

    boolean existePorCnpj(Cnpj cnpj);

    Optional<Fornecedor> buscarPorId(String id);

    /** F16.4 - Busca por trecho do nome ou do CNPJ; vazio traz todos. */
    List<Fornecedor> pesquisar(String termo);

    void salvar(Fornecedor fornecedor);

    void excluir(String id);
}
