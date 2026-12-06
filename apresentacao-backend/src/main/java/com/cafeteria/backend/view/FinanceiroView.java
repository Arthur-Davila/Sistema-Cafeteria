package com.cafeteria.backend.view;

import com.cafeteria.aplicacao.pagamento.ConsultaFinanceiraServico;
import com.cafeteria.aplicacao.pagamento.ConsultaFinanceiraServico.MovimentacaoDeCaixa;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Transacao;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** F06.7: o gerente consulta transações e movimentações de caixa de um período. */
@Route(value = "financeiro", layout = LayoutPrincipal.class)
@PageTitle("Financeiro")
public class FinanceiroView extends VerticalLayout {

    private final ConsultaFinanceiraServico consulta;
    private final DateTimePicker de = new DateTimePicker("De");
    private final DateTimePicker ate = new DateTimePicker("Até (exclusivo)");
    private final Grid<Transacao> transacoes = new Grid<>(Transacao.class, false);
    private final Grid<MovimentacaoDeCaixa> movimentos = new Grid<>(MovimentacaoDeCaixa.class, false);

    public FinanceiroView(ConsultaFinanceiraServico consulta) {
        this.consulta = consulta;
        de.setValue(LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
        ate.setValue(LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0));

        transacoes.addColumn(t -> t.criadaEm().toString()).setHeader("Quando");
        transacoes.addColumn(t -> t.forma().name()).setHeader("Forma");
        transacoes.addColumn(t -> t.valor().toString()).setHeader("Valor");
        transacoes.addColumn(t -> t.status().name()).setHeader("Status");

        movimentos.addColumn(m -> m.movimento().em().toString()).setHeader("Quando");
        movimentos.addColumn(m -> m.caixaId().substring(0, 8)).setHeader("Caixa");
        movimentos.addColumn(m -> m.movimento().pedidoId().toString().substring(0, 8)).setHeader("Pedido");
        movimentos.addColumn(m -> m.movimento().valor().toString()).setHeader("Valor");

        add(new H2("Financeiro (gerente)"),
                new HorizontalLayout(de, ate, new Button("Consultar", e -> consultar())),
                new H3("Transações"), transacoes,
                new H3("Movimentações de caixa"), movimentos);
        setPadding(true);
        consultar();
    }

    private void consultar() {
        try {
            Instant inicio = paraInstante(de.getValue());
            Instant fim = paraInstante(ate.getValue());
            transacoes.setItems(consulta.transacoesDoPeriodo(inicio, fim));
            movimentos.setItems(consulta.movimentacoesDeCaixaDoPeriodo(inicio, fim));
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
    }

    private static Instant paraInstante(LocalDateTime valor) {
        if (valor == null) {
            throw new RegraDeNegocioException("Informe o início e o fim do período.");
        }
        return valor.atZone(ZoneId.systemDefault()).toInstant();
    }
}
