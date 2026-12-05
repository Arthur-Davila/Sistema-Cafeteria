package com.cafeteria.acesso.domain.model;

/**
 * F14 RN2 - Todo funcionario tem um perfil de acesso.
 * Barista e Atendente sao cargos, nao perfis: quem opera a loja e FUNCIONARIO.
 */
public enum PerfilAcesso {
    /** Operacao: pedidos, comandas, preparo e caixa. */
    FUNCIONARIO,
    /** Cadastros, estoque, compras, financas e aprovacoes. */
    GERENTE
}
