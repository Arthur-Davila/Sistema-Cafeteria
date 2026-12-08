package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.repository.SetorRepository;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Cadastro das estações de produção (postos de cada setor) e consulta das filas. */
@Transactional
public class EstacaoServico {

    private final EstacaoRepository estacoes;
    private final SetorRepository setores;

    public EstacaoServico(EstacaoRepository estacoes, SetorRepository setores) {
        this.estacoes = estacoes;
        this.setores = setores;
    }

    public EstacaoDeProducao cadastrar(String nome, SetorId setorId) {
        SetorDeProducao setor = setores.buscarPorId(setorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado: " + setorId));
        return estacoes.salvar(EstacaoDeProducao.nova(nome, setor.id()));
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
