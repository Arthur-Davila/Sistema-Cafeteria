package com.cafeteria.backend.view;

import com.cafeteria.aplicacao.checkout.CancelamentoServico;
import com.cafeteria.aplicacao.checkout.CheckoutServico;
import com.cafeteria.aplicacao.checkout.ParcelaDePagamento;
import com.cafeteria.aplicacao.checkout.ResultadoDoCheckout;
import com.cafeteria.aplicacao.checkout.SituacaoDoCheckout;
import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.backend.config.UsuarioDeDemonstracao;
import com.cafeteria.backend.simulado.CardapioSimulado;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.FormaDePagamento;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * F04 + F06: monta o pedido em um canal (app, totem ou balcão), paga com split (pontos + dinheiro + cartão) e
 * cancela. Usa o cardápio simulado e um cliente fixo, até existirem o cardápio real e o login.
 */
@Route(value = "pedido", layout = LayoutPrincipal.class)
@RouteAlias(value = "", layout = LayoutPrincipal.class)
@PageTitle("Novo pedido")
public class NovoPedidoView extends VerticalLayout {

    private final PedidoServico pedidos;
    private final CheckoutServico checkout;
    private final CancelamentoServico cancelamento;
    private final CaixaServico caixas;

    private final Select<Canal> canal = new Select<>();
    private final ComboBox<ProdutoDoCardapio> produto = new ComboBox<>("Produto");
    private final IntegerField quantidade = new IntegerField("Quantidade");
    private final Grid<ItemPedido> itens = new Grid<>(ItemPedido.class, false);
    private final Paragraph resumo = new Paragraph("Nenhum pedido em andamento.");
    private final BigDecimalField pontos = new BigDecimalField("Pontos de fidelidade (R$)");
    private final BigDecimalField dinheiro = new BigDecimalField("Dinheiro (R$) - exige caixa aberto");
    private final BigDecimalField cartao = new BigDecimalField("Cartão (R$)");

    private Pedido pedido;
    private String chaveDoCheckout = UUID.randomUUID().toString();

    public NovoPedidoView(PedidoServico pedidos, CheckoutServico checkout, CancelamentoServico cancelamento,
                          CaixaServico caixas) {
        this.pedidos = pedidos;
        this.checkout = checkout;
        this.cancelamento = cancelamento;
        this.caixas = caixas;

        canal.setLabel("Canal");
        canal.setItems(Canal.values());
        canal.setValue(Canal.APP);

        produto.setItems(CardapioSimulado.PRODUTOS);
        produto.setItemLabelGenerator(p -> p.nome() + " - " + p.preco());
        quantidade.setMin(1);
        quantidade.setMax(20);
        quantidade.setValue(1);
        quantidade.setStepButtonsVisible(true);

        itens.addColumn(i -> i.nomeProduto()).setHeader("Produto");
        itens.addColumn(i -> i.quantidade()).setHeader("Qtd");
        itens.addColumn(i -> i.estacao().name()).setHeader("Estação");
        itens.addColumn(i -> i.subtotal().toString()).setHeader("Subtotal");
        itens.setAllRowsVisible(true);

        Button adicionar = new Button("Adicionar ao pedido", e -> adicionar());
        Button pagar = new Button("Pagar", e -> pagar());
        Button cancelar = new Button("Cancelar pedido", e -> cancelar());
        Button novo = new Button("Novo pedido", e -> reiniciar());

        add(new H2("Novo pedido"),
                new HorizontalLayout(canal, produto, quantidade, adicionar),
                itens, resumo,
                new H3("Pagamento (a soma das formas deve fechar o total; deixe em branco o que não usar)"),
                new HorizontalLayout(pontos, dinheiro, cartao),
                new HorizontalLayout(pagar, cancelar, novo));
        setPadding(true);
    }

    private void adicionar() {
        if (produto.getValue() == null || quantidade.getValue() == null) {
            Notification.show("Escolha o produto e a quantidade.");
            return;
        }
        try {
            if (pedido == null || pedido.status() != StatusPedido.AGUARDANDO_PAGAMENTO) {
                pedido = pedidos.iniciar(canal.getValue(), UsuarioDeDemonstracao.CLIENTE);
                chaveDoCheckout = UUID.randomUUID().toString();
            }
            pedido = pedidos.adicionarItem(pedido.id(), produto.getValue().id(), quantidade.getValue());
            atualizar();
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
    }

    private void pagar() {
        if (pedido == null || pedido.itens().isEmpty()) {
            Notification.show("Adicione itens ao pedido antes de pagar.");
            return;
        }
        try {
            List<ParcelaDePagamento> parcelas = new ArrayList<>();
            adicionarParcela(parcelas, FormaDePagamento.PONTOS_FIDELIDADE, pontos.getValue(), null);
            Caixa caixaAberto = caixas.buscarAbertoDoOperador(UsuarioDeDemonstracao.FUNCIONARIO).orElse(null);
            if (positivo(dinheiro.getValue()) && caixaAberto == null) {
                Notification.show("Pagamento em dinheiro exige um caixa aberto. Abra o caixa na tela Caixa.");
                return;
            }
            adicionarParcela(parcelas, FormaDePagamento.DINHEIRO, dinheiro.getValue(), caixaAberto);
            adicionarParcela(parcelas, FormaDePagamento.CARTAO_CREDITO, cartao.getValue(), null);
            ResultadoDoCheckout resultado = checkout.pagar(pedido.id(), parcelas);
            pedido = resultado.pedido();
            if (resultado.situacao() == SituacaoDoCheckout.TRANSACAO_RECUSADA) {
                chaveDoCheckout = UUID.randomUUID().toString(); // nova tentativa = nova chave de idempotência
            }
            Notification.show(resultado.mensagem());
            atualizar();
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
    }

    private void adicionarParcela(List<ParcelaDePagamento> parcelas, FormaDePagamento forma, BigDecimal valor,
                                  Caixa caixa) {
        if (!positivo(valor)) {
            return;
        }
        parcelas.add(new ParcelaDePagamento(forma, new Dinheiro(valor), chaveDoCheckout + "-" + forma.name(),
                UsuarioDeDemonstracao.CLIENTE, caixa == null ? null : caixa.id()));
    }

    private static boolean positivo(BigDecimal valor) {
        return valor != null && valor.signum() > 0;
    }

    private void cancelar() {
        if (pedido == null) {
            return;
        }
        try {
            pedido = cancelamento.solicitar(pedido.id());
            Notification.show(pedido.cancelamentoPendenteDeAprovacao()
                    ? "Pedido em preparo: o cancelamento aguarda a aprovação do gerente."
                    : "Pedido cancelado.");
            atualizar();
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
    }

    private void reiniciar() {
        pedido = null;
        chaveDoCheckout = UUID.randomUUID().toString();
        pontos.clear();
        dinheiro.clear();
        cartao.clear();
        atualizar();
    }

    private void atualizar() {
        if (pedido == null) {
            itens.setItems(List.of());
            resumo.setText("Nenhum pedido em andamento.");
            return;
        }
        itens.setItems(pedido.itens());
        String prazo = pedido.status() == StatusPedido.RECEBIDO
                ? " | prazo estimado: " + pedido.minutosEstimados() + " min"
                        + (pedido.emFilaDeEspera() ? " (fila de espera)" : "")
                : "";
        resumo.setText("Status: " + pedido.status() + " | total: " + pedido.total() + prazo);
    }
}
