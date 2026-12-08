package com.cafeteria.infraestrutura.persistence.pagamento;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.pagamento.domain.model.AjusteDeCaixa;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.model.MovimentoDeCaixa;
import com.cafeteria.pagamento.domain.model.QuebraDeCaixa;
import com.cafeteria.pagamento.domain.model.StatusDoCaixa;
import com.cafeteria.pagamento.domain.model.TipoDeAjuste;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "caixa")
public class CaixaJpa {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID operadorId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorInicial;

    @Column(nullable = false)
    private Instant abertoEm;

    private Instant fechadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDoCaixa status;

    @Column(precision = 12, scale = 2)
    private BigDecimal valorInformado;

    // quebra de caixa "achatada" nas colunas do próprio caixa (é um objeto de valor, sem identidade)
    @Column(precision = 12, scale = 2)
    private BigDecimal quebraDiferenca;

    @Column(length = 500)
    private String quebraJustificativa;

    private UUID quebraJustificadaPor;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "caixa_movimento", joinColumns = @JoinColumn(name = "caixa_id"))
    @OrderColumn(name = "ordem")
    private List<MovimentoJpa> movimentos = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "caixa_ajuste", joinColumns = @JoinColumn(name = "caixa_id"))
    @OrderColumn(name = "ordem")
    private List<AjusteJpa> ajustes = new ArrayList<>();

    protected CaixaJpa() {
    }

    @Embeddable
    public static class MovimentoJpa {
        private UUID pedidoId;
        @Column(precision = 12, scale = 2)
        private BigDecimal valor;
        private Instant registradoEm;

        protected MovimentoJpa() {
        }
    }

    @Embeddable
    public static class AjusteJpa {
        @Enumerated(EnumType.STRING)
        private TipoDeAjuste tipo;
        @Column(precision = 12, scale = 2)
        private BigDecimal valor;
        @Column(length = 200)
        private String motivo;
        private UUID responsavelId;
        private Instant registradoEm;

        protected AjusteJpa() {
        }
    }

    public static CaixaJpa de(Caixa caixa) {
        CaixaJpa jpa = new CaixaJpa();
        jpa.id = caixa.id().valor();
        jpa.operadorId = caixa.operadorId().valor();
        jpa.valorInicial = caixa.valorInicial().valor();
        jpa.abertoEm = caixa.abertoEm();
        jpa.fechadoEm = caixa.fechadoEm();
        jpa.status = caixa.status();
        jpa.valorInformado = caixa.valorInformado() == null ? null : caixa.valorInformado().valor();
        caixa.quebra().ifPresent(q -> {
            jpa.quebraDiferenca = q.diferenca();
            jpa.quebraJustificativa = q.justificativa();
            jpa.quebraJustificadaPor = q.justificadaPor() == null ? null : q.justificadaPor().valor();
        });
        for (MovimentoDeCaixa m : caixa.movimentos()) {
            MovimentoJpa x = new MovimentoJpa();
            x.pedidoId = m.pedidoId().valor();
            x.valor = m.valor().valor();
            x.registradoEm = m.em();
            jpa.movimentos.add(x);
        }
        for (AjusteDeCaixa a : caixa.ajustes()) {
            AjusteJpa x = new AjusteJpa();
            x.tipo = a.tipo();
            x.valor = a.valor().valor();
            x.motivo = a.motivo();
            x.responsavelId = a.responsavel().valor();
            x.registradoEm = a.em();
            jpa.ajustes.add(x);
        }
        return jpa;
    }

    public Caixa paraDominio() {
        QuebraDeCaixa quebra = quebraDiferenca == null ? null
                : new QuebraDeCaixa(quebraDiferenca, quebraJustificativa,
                        quebraJustificadaPor == null ? null : new FuncionarioId(quebraJustificadaPor));
        List<MovimentoDeCaixa> dominio = movimentos.stream()
                .map(m -> new MovimentoDeCaixa(new PedidoId(m.pedidoId), new Dinheiro(m.valor), m.registradoEm))
                .toList();
        List<AjusteDeCaixa> ajustesDominio = ajustes.stream()
                .map(a -> new AjusteDeCaixa(a.tipo, new Dinheiro(a.valor), a.motivo,
                        new FuncionarioId(a.responsavelId), a.registradoEm))
                .toList();
        return Caixa.reconstituir(new CaixaId(id), new FuncionarioId(operadorId), new Dinheiro(valorInicial), abertoEm,
                fechadoEm, status, dominio, ajustesDominio, valorInformado == null ? null : new Dinheiro(valorInformado), quebra);
    }
}
