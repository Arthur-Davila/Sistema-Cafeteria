package com.cafeteria.infraestrutura.compras.financeiro;

import com.cafeteria.aplicacao.compras.port.ConsultaContasAtrasadas;
import org.springframework.stereotype.Component;

/**
 * Implementacao PROVISORIA de {@link ConsultaContasAtrasadas}.
 *
 * <p>O Contas a Pagar (F09) ainda nao existe, entao nenhum fornecedor tem conta atrasada.
 * Quando o F09 for implementado, substitua esta classe por uma que consulte as contas a pagar
 * vencidas e nao pagas do fornecedor.</p>
 */
@Component
public class ContasAtrasadasProvisorio implements ConsultaContasAtrasadas {

    @Override
    public boolean possuiContaAtrasada(String fornecedorId) {
        return false;
    }
}
