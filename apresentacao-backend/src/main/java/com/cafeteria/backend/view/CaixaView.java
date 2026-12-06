package com.cafeteria.backend.view;

import com.cafeteria.aplicacao.pagamento.CaixaServico;
import com.cafeteria.backend.config.UsuarioDeDemonstracao;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pagamento.domain.model.Caixa;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Caixa (F06 RN3): abre o caixa, mostra o valor esperado em gaveta, fecha com o valor contado e, havendo quebra,
 * o gerente registra a justificativa por escrito. "Só o gerente justifica" ainda não é garantido por login.
 */
@Route(value = "caixa", layout = LayoutPrincipal.class)
@PageTitle("Caixa")
public class CaixaView extends VerticalLayout {

    private final CaixaServico caixas;
    private final BigDecimalField valorInicial = new BigDecimalField("Valor inicial na gaveta (R$)");
    private final BigDecimalField valorContado = new BigDecimalField("Valor contado na gaveta (R$)");
    private final TextArea justificativa = new TextArea("Justificativa da quebra (gerente)");
    private final Paragraph situacao = new Paragraph();
    private Caixa caixa;

    public CaixaView(CaixaServico caixas) {
        this.caixas = caixas;
        this.caixa = caixas.buscarAbertoDoOperador(UsuarioDeDemonstracao.FUNCIONARIO).orElse(null);
        justificativa.setWidth("30em");
        add(new H2("Caixa"), situacao,
                new HorizontalLayout(valorInicial, new Button("Abrir caixa", e -> abrir())),
                new HorizontalLayout(valorContado, new Button("Fechar caixa", e -> fechar())),
                justificativa, new Button("Justificar quebra", e -> justificar()));
        setPadding(true);
        atualizar();
    }

    private void abrir() {
        executar(() -> {
            if (valorInicial.getValue() == null) {
                throw new RegraDeNegocioException("Informe o valor inicial.");
            }
            caixa = caixas.abrir(UsuarioDeDemonstracao.FUNCIONARIO, new Dinheiro(valorInicial.getValue()));
        });
    }

    private void fechar() {
        executar(() -> {
            exigirCaixa();
            if (valorContado.getValue() == null) {
                throw new RegraDeNegocioException("Informe o valor contado na gaveta.");
            }
            caixa = caixas.fechar(caixa.id(), new Dinheiro(valorContado.getValue()));
        });
    }

    private void justificar() {
        executar(() -> {
            exigirCaixa();
            caixa = caixas.justificarQuebra(caixa.id(), UsuarioDeDemonstracao.GERENTE, justificativa.getValue());
        });
    }

    private void exigirCaixa() {
        if (caixa == null) {
            throw new RegraDeNegocioException("Abra um caixa primeiro.");
        }
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (RegraDeNegocioException e) {
            Notification.show(e.getMessage());
        }
        atualizar();
    }

    private void atualizar() {
        if (caixa == null) {
            situacao.setText("Nenhum caixa aberto.");
            return;
        }
        caixa = caixas.buscar(caixa.id());
        StringBuilder texto = new StringBuilder("Caixa ").append(caixa.status())
                .append(" | esperado em gaveta: ").append(caixa.valorEsperadoEmGaveta())
                .append(" | entradas em dinheiro: ").append(caixa.totalEmDinheiro());
        caixa.quebra().ifPresent(q -> texto.append(" | QUEBRA: R$ ").append(q.diferenca())
                .append(q.pendente() ? " (pendente de justificativa)" : " (justificada)"));
        situacao.setText(texto.toString());
    }
}
