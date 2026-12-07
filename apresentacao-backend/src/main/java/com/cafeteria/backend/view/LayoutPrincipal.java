package com.cafeteria.backend.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;

/** Moldura comum das telas (título + menu). Cada integrante acrescenta aqui o link da sua tela. */
public class LayoutPrincipal extends AppLayout {

    public LayoutPrincipal() {
        H1 titulo = new H1("Cafeteria");
        titulo.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0 var(--lumo-space-m)");
        HorizontalLayout menu = new HorizontalLayout(
                new RouterLink("Novo pedido", NovoPedidoView.class),
                new RouterLink("Fila de produção", FilaDeProducaoView.class),
                new RouterLink("Caixa", CaixaView.class),
                new RouterLink("Financeiro", FinanceiroView.class));
        menu.setSpacing(true);
        addToNavbar(titulo, menu);
    }
}
