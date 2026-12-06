package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.model.TipoEstacao;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Cadastro das estações de produção (Bar, Cozinha) e consulta das filas. */
@Transactional
public class EstacaoServico {

    private final EstacaoRepository estacoes;

    public EstacaoServico(EstacaoRepository estacoes) {
        this.estacoes = estacoes;
    }

    public EstacaoDeProducao cadastrar(String nome, TipoEstacao tipo) {
        return estacoes.salvar(EstacaoDeProducao.nova(nome, tipo));
    }

    public EstacaoDeProducao ativar(EstacaoId id) {
        EstacaoDeProducao estacao = buscar(id);
        estacao.ativar();
        return estacoes.salvar(estacao);
    }

    public EstacaoDeProducao desativar(EstacaoId id) {
        EstacaoDeProducao estacao = buscar(id);
        estacao.desativar();
        return estacoes.salvar(estacao);
    }

    public List<EstacaoDeProducao> listar() {
        return estacoes.listarTodas();
    }

    @Transactional(readOnly = true)
    public EstacaoDeProducao buscar(EstacaoId id) {
        return estacoes.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estação não encontrada: " + id));
    }
}
