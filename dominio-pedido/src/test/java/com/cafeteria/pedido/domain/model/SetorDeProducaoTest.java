package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F04.4: setor produtivo cadastrado pelo gerente. */
class SetorDeProducaoTest {

    @Test
    void setorNovoComecaAtivoEGuardaONomeSemEspacosSobrando() {
        SetorDeProducao setor = SetorDeProducao.novo("  Confeitaria ");
        assertEquals("Confeitaria", setor.nome());
        assertTrue(setor.ativo());
    }

    @Test
    void nomeEhObrigatorio() {
        assertThrows(RegraDeNegocioException.class, () -> SetorDeProducao.novo(" "));
        assertThrows(RegraDeNegocioException.class, () -> SetorDeProducao.novo(null));
    }

    @Test
    void podeSerRenomeadoEDesativado() {
        SetorDeProducao setor = SetorDeProducao.novo("Bar");
        setor.renomear("Bebidas");
        setor.desativar();

        assertEquals("Bebidas", setor.nome());
        assertFalse(setor.ativo());
        setor.ativar();
        assertTrue(setor.ativo());
        assertThrows(RegraDeNegocioException.class, () -> setor.renomear(""));
    }
}
