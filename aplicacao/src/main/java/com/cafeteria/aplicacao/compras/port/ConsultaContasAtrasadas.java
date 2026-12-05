package com.cafeteria.aplicacao.compras.port;

/**
 * F10 RN2 / F09 RN2 - Pergunta ao financeiro se o fornecedor tem conta a pagar atrasada.
 *
 * <p>O Contas a Pagar (F09) ficou como entrega extra. Enquanto ele nao existir, a infraestrutura
 * usa uma implementacao provisoria que responde "nao". Quando o F09 for feito, basta trocar a
 * implementacao: compras nao precisa mudar.</p>
 */
public interface ConsultaContasAtrasadas {

    boolean possuiContaAtrasada(String fornecedorId);
}
