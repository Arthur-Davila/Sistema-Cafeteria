package com.cafeteria.backend.view;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.backend.config.UsuarioDeDemonstracao;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * KDS (F04): fila de produção. O funcionário inicia o preparo, marca como pronto e entrega; o gerente aprova ou nega
 * cancelamentos de pedidos em preparo. Mostra a ocupação e a fila de cada estação (F04.5). Atualiza a cada 3 segundos.
 */
@Route(value = "fila", layout = LayoutPrincipal.class)
@PageTitle("Fila de produção")
public class FilaDeProducaoView extends VerticalLayout {

    private final PedidoServico pedidos;
    private final CancelamentoServico cancelamento;
    private final EstacaoServico estacoes;

    private final Grid<Pedido> grade = new Grid<>(Pedido.class, false);
    private final VerticalLayout filasPorEstacao = new VerticalLayout();
    private Registration poll;

    public FilaDeProducaoView(PedidoServico pedidos, CancelamentoServico cancelamento, EstacaoServico estacoes) {
        this.pedidos = pedidos;
        this.cancelamento = cancelamento;
        this.estacoes = estacoes;

        grade.addColumn(p -> p.id().toString().substring(0, 8)).setHeader("Pedido");
        grade.addColumn(p -> p.canal().name()).setHeader("Canal");
        grade.addColumn(p -> p.status().name()).setHeader("Status");
        grade.addColumn(p -> p.itens().stream().map(this::descricaoDoItem).collect(Collectors.joining(", ")))
                .setHeader("Itens");
        grade.addColumn(p -> p.minutosEstimados() + " min" + (p.emFilaDeEspera() ? " (em espera)" : ""))
                .setHeader("Prazo");
        grade.addColumn(p -> p.cancelamentoPendenteDeAprovacao() ? "Aguardando gerente" : "").setHeader("Cancelamento");
        grade.setSizeFull();

        HorizontalLayout acoes = new HorizontalLayout(
                new Button("Iniciar preparo", e -> agir(id -> pedidos.iniciarPreparo(id))),
                new Button("Marcar como pronto", e -> agir(id -> pedidos.marcarComoPronto(id))),
                new Button("Entregar", e -> agir(id -> pedidos.entregar(id))),
                new Button("Gerente: aprovar cancelamento",
                        e -> agir(id -> cancelamento.aprovar(id, UsuarioDeDemonstracao.GERENTE))),
                new Button("Gerente: negar cancelamento", e -> agir(id -> cancelamento.negar(id))),
                new Button("Atualizar", e -> atualizar()));

        add(new H2("Fila de produção"), filasPorEstacao, acoes, new H3("Pedidos"), grade);
        setPadding(true);
        setSizeFull();
    }

    private String descricaoDoItem(ItemPedido item) {
        return item.quantidade() + "x " + item.nomeProduto();
    }

    private void agir(Consumer<PedidoId> acao) {
        Pedido selecionado = grade.asSingleSelect().getValue();
        if (selecionado == null) {
            Notification.show("Selecione um pedido na lista.");
            return;
        }
        try {
            acao.accept(selecionado.id());
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
        atualizar();
    }

    private void atualizar() {
        List<Pedido> visiveis = new ArrayList<>();
        for (StatusPedido status : List.of(StatusPedido.RECEBIDO, StatusPedido.EM_PREPARO, StatusPedido.PRONTO)) {
            visiveis.addAll(pedidos.listarPorStatus(status));
        }
        grade.setItems(visiveis);

        filasPorEstacao.removeAll();
        for (EstacaoDeProducao e : estacoes.listar()) {
            filasPorEstacao.add(new Paragraph(descricaoDaEstacao(e)));
        }
    }

    private String descricaoDaEstacao(EstacaoDeProducao e) {
        String fila = e.fila().stream()
                .map(f -> f.pedidoId().toString().substring(0, 8) + " (" + f.minutos() + " min)")
                .collect(Collectors.joining(", "));
        return e.nome() + ": " + e.minutosDeEspera() + " min de espera" + (e.lotada() ? " (LOTADA)" : "")
                + " | fila: " + (fila.isEmpty() ? "vazia" : fila);
    }

    @Override
    protected void onAttach(AttachEvent evento) {
        UI ui = evento.getUI();
        ui.setPollInterval(3000);
        poll = ui.addPollListener(e -> atualizar());
        atualizar();
    }

    @Override
    protected void onDetach(DetachEvent evento) {
        if (poll != null) {
            poll.remove();
        }
        evento.getUI().setPollInterval(-1);
    }
}
