package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RN2 do F04: reserva de estoque por 10 minutos (prevenção de overselling). */
class PoliticaDeReservaTest {

    static final Instant AGORA = Instant.parse("2026-11-30T10:00:00Z");
    final PoliticaDeReserva politica = new PoliticaDeReserva();
    final ProdutoId croissant = ProdutoId.novo();

    @Test
    void reservaDentroDoEstoqueFunciona() {
        ReservaDeEstoque reserva = politica.reservar(PedidoId.novo(), croissant, 2, 5, List.of(), AGORA);
        assertEquals(2, reserva.quantidade());
        assertTrue(reserva.estaAtiva(AGORA));
        assertEquals(AGORA.plusSeconds(600), reserva.expiraEm());
    }

    @Test
    void oSegundoClienteNaoConsegueReservarOUltimoItem() {
        PedidoId primeiro = PedidoId.novo();
        ReservaDeEstoque reservaDoPrimeiro = politica.reservar(primeiro, croissant, 1, 1, List.of(), AGORA);

        assertThrows(EstoqueIndisponivelException.class,
                () -> politica.reservar(PedidoId.novo(), croissant, 1, 1, List.of(reservaDoPrimeiro), AGORA));
    }

    @Test
    void reservaExpiradaLiberaOEstoque() {
        ReservaDeEstoque antiga = politica.reservar(PedidoId.novo(), croissant, 1, 1, List.of(), AGORA);
        Instant depoisDe10Min = AGORA.plusSeconds(601);

        assertFalse(antiga.estaAtiva(depoisDe10Min));
        ReservaDeEstoque nova = politica.reservar(PedidoId.novo(), croissant, 1, 1, List.of(antiga), depoisDe10Min);
        assertTrue(nova.estaAtiva(depoisDe10Min));
    }

    @Test
    void aReservaDoProprioPedidoNaoConta() {
        PedidoId pedido = PedidoId.novo();
        ReservaDeEstoque minha = politica.reservar(pedido, croissant, 1, 1, List.of(), AGORA);

        assertEquals(1, politica.disponivel(1, List.of(minha), pedido, AGORA));
        assertEquals(0, politica.disponivel(1, List.of(minha), PedidoId.novo(), AGORA));
    }

    @Test
    void reservaLiberadaOuConsumidaNaoBloqueiaOEstoque() {
        ReservaDeEstoque reserva = politica.reservar(PedidoId.novo(), croissant, 3, 3, List.of(), AGORA);
        reserva.liberar();

        assertEquals(3, politica.disponivel(3, List.of(reserva), PedidoId.novo(), AGORA));
    }

    @Test
    void reservaExpiradaNaoPodeSerConsumida() {
        ReservaDeEstoque reserva = politica.reservar(PedidoId.novo(), croissant, 1, 1, List.of(), AGORA);
        assertThrows(com.cafeteria.compartilhado.domain.RegraDeNegocioException.class,
                () -> reserva.consumir(AGORA.plusSeconds(601)));
    }
}
