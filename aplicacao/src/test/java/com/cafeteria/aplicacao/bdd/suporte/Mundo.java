package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.aplicacao.acesso.service.FuncionarioService;
import com.cafeteria.aplicacao.compras.evento.EntradaEstoqueObserver;
import com.cafeteria.aplicacao.compras.evento.PublicadorOrdemCompraRecebida;
import com.cafeteria.aplicacao.compras.service.FornecedorService;
import com.cafeteria.aplicacao.compras.service.OrdemCompraService;
import com.cafeteria.aplicacao.estoque.service.EstoqueService;

import java.util.List;

/**
 * Estado compartilhado de um cenario: repositorios em memoria e os servicos reais da aplicacao.
 * E recriado antes de cada cenario (ver {@code PassosComuns}), entao um cenario nao afeta o outro.
 */
public final class Mundo {

    private static Mundo atual;

    public final RelogioAjustavel relogio = new RelogioAjustavel();
    public final CodificadorSenhaFalso codificador = new CodificadorSenhaFalso();

    public final FuncionarioRepositoryEmMemoria funcionarios = new FuncionarioRepositoryEmMemoria();
    public final FornecedorRepositoryEmMemoria fornecedores = new FornecedorRepositoryEmMemoria();
    public final OrdemCompraRepositoryEmMemoria ordens = new OrdemCompraRepositoryEmMemoria();
    public final ContasAtrasadasFalso contasAtrasadas = new ContasAtrasadasFalso();
    public final LoteEstoqueRepositoryEmMemoria lotes = new LoteEstoqueRepositoryEmMemoria();

    public final EstoqueService estoqueService = new EstoqueService(lotes, relogio);
    public final PublicadorOrdemCompraRecebida publicador =
            new PublicadorOrdemCompraRecebida(List.of(new EntradaEstoqueObserver(estoqueService)));

    public final FuncionarioService funcionarioService = new FuncionarioService(funcionarios, codificador);
    public final FornecedorService fornecedorService = new FornecedorService(fornecedores, ordens, contasAtrasadas);
    public final OrdemCompraService ordemCompraService =
            new OrdemCompraService(ordens, fornecedores, contasAtrasadas, publicador, relogio);

    /** Ultima excecao lancada por uma acao do cenario (null se deu certo). */
    public RuntimeException erro;

    private Mundo() {
    }

    public static void novo() {
        atual = new Mundo();
    }

    public static Mundo atual() {
        return atual;
    }

    /** Executa a acao guardando o erro, para o passo "Entao" conferir depois. */
    public void tentar(Runnable acao) {
        erro = null;
        try {
            acao.run();
        } catch (RuntimeException e) {
            erro = e;
        }
    }
}
