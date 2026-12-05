package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.aplicacao.compras.port.FornecedorRepository;
import com.cafeteria.compras.domain.model.Cnpj;
import com.cafeteria.compras.domain.model.Fornecedor;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FornecedorRepositoryEmMemoria implements FornecedorRepository {

    private final Map<String, Fornecedor> dados = new LinkedHashMap<>();

    @Override
    public boolean existePorCnpj(Cnpj cnpj) {
        return dados.values().stream().anyMatch(f -> f.getCnpj().equals(cnpj));
    }

    @Override
    public Optional<Fornecedor> buscarPorId(String id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<Fornecedor> pesquisar(String termo) {
        String texto = termo == null ? "" : termo.trim().toLowerCase();
        String digitos = texto.replaceAll("\\D", "");
        return dados.values().stream()
                .filter(f -> texto.isEmpty()
                        || f.getRazaoSocial().toLowerCase().contains(texto)
                        || (!digitos.isEmpty() && f.getCnpj().numero().contains(digitos)))
                .sorted(Comparator.comparing(Fornecedor::getRazaoSocial))
                .toList();
    }

    @Override
    public void salvar(Fornecedor fornecedor) {
        dados.put(fornecedor.getId(), fornecedor);
    }

    @Override
    public void excluir(String id) {
        dados.remove(id);
    }

    public Optional<Fornecedor> buscarPorRazaoSocial(String razaoSocial) {
        return dados.values().stream().filter(f -> f.getRazaoSocial().equals(razaoSocial)).findFirst();
    }
}
