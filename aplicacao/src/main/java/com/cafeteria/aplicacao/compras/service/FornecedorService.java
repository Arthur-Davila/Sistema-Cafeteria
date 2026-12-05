package com.cafeteria.aplicacao.compras.service;

import com.cafeteria.aplicacao.compras.port.ConsultaContasAtrasadas;
import com.cafeteria.aplicacao.compras.port.FornecedorRepository;
import com.cafeteria.aplicacao.compras.port.OrdemCompraRepository;
import com.cafeteria.compras.domain.model.Contato;
import com.cafeteria.compras.domain.model.Fornecedor;
import com.cafeteria.compras.domain.model.FornecedorNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/** Casos de uso do F16 - Gestao de Fornecedores. */
@Service
public class FornecedorService {

    private final FornecedorRepository fornecedores;
    private final OrdemCompraRepository ordens;
    private final ConsultaContasAtrasadas contas;
    private final CadastroFornecedor cadastro;

    public FornecedorService(FornecedorRepository fornecedores, OrdemCompraRepository ordens,
                             ConsultaContasAtrasadas contas) {
        this.fornecedores = Objects.requireNonNull(fornecedores, "fornecedores");
        this.ordens = Objects.requireNonNull(ordens, "ordens");
        this.contas = Objects.requireNonNull(contas, "contas");
        this.cadastro = new CadastroFornecedor(fornecedores);
    }

    /** F16.1 */
    @Transactional
    public Fornecedor cadastrar(CadastrarFornecedorComando comando) {
        return cadastro.cadastrar(comando);
    }

    /** F16.2 */
    @Transactional
    public Fornecedor atualizarContatos(String id, List<Contato> contatos) {
        Fornecedor fornecedor = obter(id);
        fornecedor.atualizarContatos(contatos);
        fornecedores.salvar(fornecedor);
        return fornecedor;
    }

    @Transactional
    public Fornecedor atualizarDados(String id, String razaoSocial, int prazoEntregaDias) {
        Fornecedor fornecedor = obter(id);
        fornecedor.atualizarDados(razaoSocial, prazoEntregaDias);
        fornecedores.salvar(fornecedor);
        return fornecedor;
    }

    /** F16.3 */
    @Transactional
    public Fornecedor inativar(String id) {
        Fornecedor fornecedor = obter(id);
        fornecedor.inativar();
        fornecedores.salvar(fornecedor);
        return fornecedor;
    }

    @Transactional
    public Fornecedor reativar(String id) {
        Fornecedor fornecedor = obter(id);
        fornecedor.reativar();
        fornecedores.salvar(fornecedor);
        return fornecedor;
    }

    /** F16 RN2 - So exclui quem nunca teve ordem de compra nem conta a pagar. */
    @Transactional
    public void excluir(String id) {
        Fornecedor fornecedor = obter(id);
        if (ordens.existePorFornecedor(fornecedor.getId()) || contas.possuiContaAtrasada(fornecedor.getId())) {
            throw new IllegalStateException(
                    "fornecedor com ordens de compra ou contas vinculadas so pode ser inativado");
        }
        fornecedores.excluir(fornecedor.getId());
    }

    /** F16.4 */
    @Transactional(readOnly = true)
    public List<Fornecedor> pesquisar(String termo) {
        return fornecedores.pesquisar(termo == null ? "" : termo.trim());
    }

    @Transactional(readOnly = true)
    public Fornecedor obter(String id) {
        return fornecedores.buscarPorId(id).orElseThrow(() -> new FornecedorNaoEncontradoException(id));
    }
}
