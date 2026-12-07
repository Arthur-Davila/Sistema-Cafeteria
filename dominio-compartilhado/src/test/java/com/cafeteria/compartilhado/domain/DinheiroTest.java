package com.cafeteria.compartilhado.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DinheiroTest {

    @Test
    void somaESubtraiComDuasCasasDecimais() {
        Dinheiro total = Dinheiro.de("10.10").somar(Dinheiro.de("0.20"));
        assertEquals(Dinheiro.de("10.30"), total);
        assertEquals(Dinheiro.de("9.80"), total.subtrair(Dinheiro.de("0.50")));
    }

    @Test
    void multiplicaPorQuantidade() {
        assertEquals(Dinheiro.reais(36), Dinheiro.reais(12).multiplicar(3));
    }

    @Test
    void arredondaParaDuasCasas() {
        assertEquals(Dinheiro.de("2.35"), Dinheiro.de("2.345"));
    }

    @Test
    void comparaValores() {
        assertTrue(Dinheiro.reais(5).ehMaiorQue(Dinheiro.reais(4)));
        assertFalse(Dinheiro.reais(4).ehMaiorQue(Dinheiro.reais(4)));
        assertTrue(Dinheiro.ZERO.ehZero());
        assertTrue(Dinheiro.reais(-1).ehNegativo());
        assertTrue(Dinheiro.reais(1).ehPositivo());
    }
}
