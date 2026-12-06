package com.cafeteria.aplicacao.assinatura.service;

import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.MoagemCafe;
import com.cafeteria.assinatura.domain.model.PeriodicidadeAssinatura;
import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import com.cafeteria.assinatura.domain.model.StatusAssinatura;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AssinaturaDomainRulesTest {
    @Test
    void consideraAniversariosMensaisDeDatasNoFimDoMes() {
        Assinatura assinatura = novaAssinatura(LocalDate.of(2026, 1, 31));

        assertEquals(3, assinatura.mesesAtivosAte(LocalDate.of(2026, 4, 30)));
    }

    @Test
    void suspendeAssinaturaAposTresFalhasDePagamentoConsecutivas() {
        Assinatura assinatura = novaAssinatura(LocalDate.of(2026, 1, 1));

        assinatura.registrarFalha(LocalDate.of(2026, 1, 1));
        assertEquals(StatusAssinatura.INADIMPLENTE, assinatura.getStatus());
        assinatura.registrarFalha(LocalDate.of(2026, 1, 2));
        assertEquals(StatusAssinatura.INADIMPLENTE, assinatura.getStatus());
        assinatura.registrarFalha(LocalDate.of(2026, 1, 3));

        assertEquals(StatusAssinatura.SUSPENSA, assinatura.getStatus());
        assinatura.cancelar();
        assertEquals(StatusAssinatura.CANCELADA, assinatura.getStatus());
    }

    @Test
    void regularizacaoReabreCobrancaSemReativarBeneficiosAntesDoPagamento() {
        Assinatura assinatura = novaAssinatura(LocalDate.of(2026, 1, 1));
        assinatura.registrarPagamentoAprovado(LocalDate.of(2026, 1, 1));
        assinatura.registrarFalha(LocalDate.of(2026, 1, 2));
        assinatura.registrarFalha(LocalDate.of(2026, 1, 3));
        assinatura.registrarFalha(LocalDate.of(2026, 1, 4));

        assinatura.solicitarRegularizacao(LocalDate.of(2026, 1, 10));
        assertEquals(StatusAssinatura.PENDENTE_PAGAMENTO, assinatura.getStatus());
        assertEquals(LocalDate.of(2026, 1, 10), assinatura.getProximaCobranca());
        assertEquals(0, assinatura.getTentativasFalhas());

        assinatura.registrarPagamentoAprovado(LocalDate.of(2026, 1, 10));

        assertEquals(2, assinatura.mesesAtivosAte(LocalDate.of(2026, 4, 4)));
    }

    @Test
    void impedeMaisDeTresPausasNoMesmoAnoEExigeRetomadaEmAteNoventaDias() {
        Assinatura assinatura = novaAssinatura(LocalDate.of(2026, 1, 1));
        assinatura.registrarPagamentoAprovado(LocalDate.of(2026, 1, 1));

        for (int i = 0; i < 3; i++) {
            LocalDate inicio = LocalDate.of(2026, 1, 10).plusDays(i * 100L);
            assinatura.pausar(inicio, inicio.plusDays(90));
            assinatura.retomar(inicio.plusDays(90));
        }

        LocalDate quartaPausa = LocalDate.of(2026, 12, 1);
        assertThrows(
                IllegalStateException.class,
                () -> assinatura.pausar(quartaPausa, quartaPausa.plusDays(1)));
    }

    private static Assinatura novaAssinatura(LocalDate inicio) {
        PlanoAssinatura plano = new PlanoAssinatura(
                "Mensal", PeriodicidadeAssinatura.MENSAL,
                new BigDecimal("100.00"), new BigDecimal("10.00"));
        return new Assinatura(
                "CLIENTE-1", plano, "01000-000", 1L,
                TorraCafe.MEDIA, MoagemCafe.GRAO, inicio);
    }
}
