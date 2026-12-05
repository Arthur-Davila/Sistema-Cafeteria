package com.cafeteria.infraestrutura.compras.persistence;

import com.cafeteria.aplicacao.compras.port.FornecedorRepository;
import com.cafeteria.compras.domain.model.Cnpj;
import com.cafeteria.compras.domain.model.Fornecedor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FornecedorRepositoryAdapter implements FornecedorRepository {

    private final SpringDataFornecedorRepository repository;

    public FornecedorRepositoryAdapter(SpringDataFornecedorRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorCnpj(Cnpj cnpj) {
        return repository.existsByCnpj(cnpj.numero());
    }

    @Override
    public Optional<Fornecedor> buscarPorId(String id) {
        return repository.findById(id).map(FornecedorEntity::paraDominio);
    }

    @Override
    public List<Fornecedor> pesquisar(String termo) {
        String texto = termo == null ? "" : termo.trim();
        String digitos = texto.replaceAll("\\D", "");
        return repository.pesquisar(texto, digitos).stream().map(FornecedorEntity::paraDominio).toList();
    }

    @Override
    public void salvar(Fornecedor fornecedor) {
        FornecedorEntity entidade = repository.findById(fornecedor.getId())
                .orElseGet(() -> FornecedorEntity.de(fornecedor));
        entidade.atualizar(fornecedor);
        repository.save(entidade);
    }

    @Override
    public void excluir(String id) {
        repository.deleteById(id);
    }
}
