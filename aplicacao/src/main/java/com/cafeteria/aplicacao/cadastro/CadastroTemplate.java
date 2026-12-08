package com.cafeteria.aplicacao.cadastro;

/**
 * Padrao Template Method.
 *
 * <p>Todo cadastro segue o mesmo roteiro: validar os dados, conferir unicidade no banco,
 * criar o objeto de dominio, salvar e, se precisar, fazer algo depois. O roteiro fica fixo
 * no metodo {@link #cadastrar(Object)}, que e {@code final}; cada cadastro (Funcionario, Fornecedor...)
 * preenche so os passos que mudam.</p>
 *
 * <p>Atencao: as subclasses nao devem ser beans do Spring com {@code @Transactional}
 * (o proxy nao consegue interceptar metodo final). Os servicos criam a subclasse e chamam
 * o template dentro do proprio metodo transacional.</p>
 *
 * @param <C> comando com os dados de entrada
 * @param <T> objeto de dominio criado
 */
public abstract class CadastroTemplate<C, T> {

    /** O metodo-template: a ordem dos passos nao pode ser alterada pelas subclasses. */
    public final T cadastrar(C comando) {
        if (comando == null) {
            throw new IllegalArgumentException("dados do cadastro sao obrigatorios");
        }
        validar(comando);
        verificarUnicidade(comando);
        T novo = criar(comando);
        salvar(novo);
        aposCadastrar(novo);
        return novo;
    }

    /** Passo 1: validacoes que nao dependem do banco (campos obrigatorios, formato...). */
    protected void validar(C comando) {
        // por padrao, as validacoes ficam no construtor do objeto de dominio
    }

    /** Passo 2: regra de unicidade, que exige consulta ao banco. */
    protected abstract void verificarUnicidade(C comando);

    /** Passo 3: cria o objeto de dominio. */
    protected abstract T criar(C comando);

    /** Passo 4: grava no repositorio. */
    protected abstract void salvar(T novo);

    /** Passo 5 (gancho opcional): algo a fazer depois de salvar. */
    protected void aposCadastrar(T novo) {
    }
}
