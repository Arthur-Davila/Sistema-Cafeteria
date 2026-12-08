package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;
import com.cafeteria.pedido.domain.repository.ProdutoSetorRepository;
import com.cafeteria.pedido.domain.repository.SetorRepository;

import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * F04.4: cadastro dos setores produtivos (Bar, Cozinha, ...) e do vínculo de cada produto com o setor que o produz.
 * O vínculo mora no contexto Pedido para não alterar o cadastro do cardápio, que é de outro integrante (F12).
 */
@Transactional
public class SetorServico {

    private final SetorRepository setores;
    private final ProdutoSetorRepository vinculos;

    public SetorServico(SetorRepository setores, ProdutoSetorRepository vinculos) {
        this.setores = setores;
        this.vinculos = vinculos;
    }

    public SetorDeProducao cadastrar(String nome) {
        SetorDeProducao novo = SetorDeProducao.novo(nome);
        garantirNomeLivre(novo.nome(), null);
        return setores.salvar(novo);
    }

    public SetorDeProducao renomear(SetorId id, String novoNome) {
        SetorDeProducao setor = buscar(id);
        setor.renomear(novoNome);
        garantirNomeLivre(setor.nome(), id);
        return setores.salvar(setor);
    }

    public SetorDeProducao ativar(SetorId id) {
        SetorDeProducao setor = buscar(id);
        setor.ativar();
        return setores.salvar(setor);
    }

    public SetorDeProducao desativar(SetorId id) {
        SetorDeProducao setor = buscar(id);
        setor.desativar();
        return setores.salvar(setor);
    }

    /** Define qual setor produz o produto. Só aceita setor existente e ativo. */
    public void vincularProduto(ProdutoId produtoId, SetorId setorId) {
        SetorDeProducao setor = buscar(setorId);
        if (!setor.ativo()) {
            throw new RegraDeNegocioException("O setor " + setor.nome() + " está inativo.");
        }
        vinculos.vincular(produtoId, setorId);
    }

    @Transactional(readOnly = true)
    public Optional<SetorDeProducao> setorDoProduto(ProdutoId produtoId) {
        return vinculos.setorDo(produtoId).flatMap(setores::buscarPorId);
    }

    @Transactional(readOnly = true)
    public Map<ProdutoId, SetorId> vinculos() {
        return vinculos.todos();
    }

    @Transactional(readOnly = true)
    public List<SetorDeProducao> listar() {
        return setores.listarTodos();
    }

    @Transactional(readOnly = true)
    public SetorDeProducao buscar(SetorId id) {
        return setores.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado: " + id));
    }

    /** Nome de cada setor pelo id, para as telas mostrarem o nome em vez do identificador. */
    @Transactional(readOnly = true)
    public Map<SetorId, String> nomesPorId() {
        Map<SetorId, String> nomes = new LinkedHashMap<>();
        setores.listarTodos().forEach(s -> nomes.put(s.id(), s.nome()));
        return nomes;
    }

    private void garantirNomeLivre(String nome, SetorId ignorar) {
        setores.buscarPorNome(nome)
                .filter(existente -> !existente.id().equals(ignorar))
                .ifPresent(existente -> {
                    throw new RegraDeNegocioException("Já existe um setor chamado " + existente.nome() + ".");
                });
    }
}
