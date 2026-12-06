package com.cafeteria.infraestrutura.promocoes.persistence;

import com.cafeteria.aplicacao.promocoes.port.CarrinhoRepository;
import com.cafeteria.promocoes.domain.model.Carrinho;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CarrinhoRepositoryAdapter implements CarrinhoRepository {
    private final SpringDataCarrinhoRepository repository;
    public CarrinhoRepositoryAdapter(SpringDataCarrinhoRepository repository) { this.repository = repository; }
    @Override public Optional<Carrinho> buscarPorId(String id) { return repository.findById(id); }
    @Override public Carrinho salvar(Carrinho carrinho) { return repository.save(carrinho); }
    @Override public void excluir(String id) { repository.deleteById(id); }
}
