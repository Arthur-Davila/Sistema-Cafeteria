package com.cafeteria.aplicacao.bdd.suporte;

import com.cafeteria.aplicacao.compras.port.ConsultaContasAtrasadas;

import java.util.HashSet;
import java.util.Set;

/** Faz o papel do F09 nos testes: o cenario diz quem esta com conta atrasada. */
public class ContasAtrasadasFalso implements ConsultaContasAtrasadas {

    private final Set<String> atrasados = new HashSet<>();

    public void marcarAtrasado(String fornecedorId) {
        atrasados.add(fornecedorId);
    }

    @Override
    public boolean possuiContaAtrasada(String fornecedorId) {
        return atrasados.contains(fornecedorId);
    }
}
