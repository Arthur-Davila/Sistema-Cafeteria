package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstacaoDeProducaoTest {
    static final SetorId BAR = SetorId.novo();
    static final SetorId COZINHA = SetorId.novo();

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");

    @Test
    void esperaESomaDosMinutosDaFila() {
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", BAR);
        bar.enfileirar(PedidoId.novo(), 4, AGORA);
        bar.enfileirar(PedidoId.novo(), 6, AGORA);
        assertEquals(10, bar.minutosDeEspera());
        assertFalse(bar.lotada());
    }

    @Test
    void acimaDe15MinutosEstaLotada() {
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", BAR);
        bar.enfileirar(PedidoId.novo(), 16, AGORA);
        assertTrue(bar.lotada());
    }

    @Test
    void removerDaFilaDiminuiAEspera() {
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", BAR);
        PedidoId pedido = PedidoId.novo();
        bar.enfileirar(pedido, 8, AGORA);
        assertTrue(bar.remover(pedido));
        assertEquals(0, bar.minutosDeEspera());
        assertFalse(bar.remover(pedido));
    }

    @Test
    void naoEnfileiraOMesmoPedidoDuasVezesNemEmEstacaoInativa() {
        EstacaoDeProducao bar = EstacaoDeProducao.nova("Bar", BAR);
        PedidoId pedido = PedidoId.novo();
        bar.enfileirar(pedido, 3, AGORA);
        assertThrows(RegraDeNegocioException.class, () -> bar.enfileirar(pedido, 3, AGORA));

        bar.desativar();
        assertThrows(RegraDeNegocioException.class, () -> bar.enfileirar(PedidoId.novo(), 3, AGORA));
    }
}
