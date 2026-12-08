package com.cafeteria.aplicacao.compras.service;

import com.cafeteria.aplicacao.cadastro.CadastroTemplate;
import com.cafeteria.aplicacao.compras.port.FornecedorRepository;
import com.cafeteria.compras.domain.model.Cnpj;
import com.cafeteria.compras.domain.model.CnpjDuplicadoException;
import com.cafeteria.compras.domain.model.Fornecedor;

/** Template Method aplicado ao F16: mesmo roteiro do cadastro de funcionario, passos diferentes. */
class CadastroFornecedor extends CadastroTemplate<CadastrarFornecedorComando, Fornecedor> {

    private final FornecedorRepository fornecedores;

    CadastroFornecedor(FornecedorRepository fornecedores) {
        this.fornecedores = fornecedores;
    }

    @Override
    protected void validar(CadastrarFornecedorComando comando) {
        new Cnpj(comando.cnpj()); // RN1: digitos verificadores, antes de ir ao banco
    }

    @Override
    protected void verificarUnicidade(CadastrarFornecedorComando comando) {
        Cnpj cnpj = new Cnpj(comando.cnpj());
        if (fornecedores.existePorCnpj(cnpj)) { // RN1: unicidade
            throw new CnpjDuplicadoException(cnpj);
        }
    }

    @Override
    protected Fornecedor criar(CadastrarFornecedorComando comando) {
        return Fornecedor.cadastrar(new Cnpj(comando.cnpj()), comando.razaoSocial(),
                comando.prazoEntregaDias(), comando.contatos());
    }

    @Override
    protected void salvar(Fornecedor novo) {
        fornecedores.salvar(novo);
    }
}
