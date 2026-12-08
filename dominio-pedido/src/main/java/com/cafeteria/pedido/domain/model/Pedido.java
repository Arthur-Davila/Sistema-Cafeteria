package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Raiz do agregado Pedido (F04). Concentra o ciclo de vida e as regras de cancelamento (RN3).
 * Outros agregados (cliente, produto, pagamento) são referenciados apenas por identificador.
 */
public class Pedido {

    private final PedidoId id;
    private final Canal canal;
    private final ClienteId clienteId; // opcional: Totem e balcão podem ser anônimos
    private final Instant criadoEm;
    private StatusPedido status;
    private final List<ItemPedido> itens;
    private final List<RegistroDeStatus> historico;
    private Dinheiro descontoPromocional;
    private boolean emFilaDeEspera;
    private int minutosEstimados;
    private boolean cancelamentoPendenteDeAprovacao;

    private Pedido(PedidoId id, Canal canal, ClienteId clienteId, Instant criadoEm, StatusPedido status,
                   List<ItemPedido> itens, List<RegistroDeStatus> historico, Dinheiro descontoPromocional,
                   boolean emFilaDeEspera,
                   int minutosEstimados, boolean cancelamentoPendenteDeAprovacao) {
        this.id = Objects.requireNonNull(id);
        this.canal = Objects.requireNonNull(canal, "O canal é obrigatório.");
        this.clienteId = clienteId;
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.status = Objects.requireNonNull(status);
        this.itens = new ArrayList<>(itens);
        this.historico = new ArrayList<>(historico);
        this.descontoPromocional = Objects.requireNonNull(descontoPromocional);
        this.emFilaDeEspera = emFilaDeEspera;
        this.minutosEstimados = minutosEstimados;
        this.cancelamentoPendenteDeAprovacao = cancelamentoPendenteDeAprovacao;
    }

    /** Cria um pedido novo, ainda no carrinho (AGUARDANDO_PAGAMENTO). */
    public static Pedido novo(Canal canal, ClienteId clienteId, Instant agora) {
        Pedido pedido = new Pedido(PedidoId.novo(), canal, clienteId, agora, StatusPedido.AGUARDANDO_PAGAMENTO,
                List.of(), List.of(), Dinheiro.ZERO, false, 0, false);
        pedido.historico.add(new RegistroDeStatus(StatusPedido.AGUARDANDO_PAGAMENTO, agora, "Pedido criado"));
        return pedido;
    }

    /** Usado pela camada de persistência para recriar o agregado sem passar pelas regras. */
    public static Pedido reconstituir(PedidoId id, Canal canal, ClienteId clienteId, Instant criadoEm,
                                      StatusPedido status, List<ItemPedido> itens, List<RegistroDeStatus> historico,
                                      Dinheiro descontoPromocional, boolean emFilaDeEspera, int minutosEstimados,
                                      boolean cancelamentoPendenteDeAprovacao) {
        return new Pedido(id, canal, clienteId, criadoEm, status, itens, historico, descontoPromocional,
                emFilaDeEspera,
                minutosEstimados, cancelamentoPendenteDeAprovacao);
    }

    // ------------------------------------------------------------------ itens

    /** Lança exceção se o pedido não aceita mais alterações nos itens. */
    public void garantirQuePodeSerAlterado() {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException("Só é possível alterar os itens antes do pagamento.");
        }
    }

    public void adicionarItem(ItemPedido novo) {
        garantirQuePodeSerAlterado();
        descontoPromocional = Dinheiro.ZERO;
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido existente = itens.get(i);
            if (existente.produtoId().equals(novo.produtoId())) {
                itens.set(i, existente.comQuantidade(existente.quantidade() + novo.quantidade()));
                return;
            }
        }
        itens.add(novo);
    }

    public void removerItem(ProdutoId produtoId) {
        garantirQuePodeSerAlterado();
        boolean removido = itens.removeIf(item -> item.produtoId().equals(produtoId));
        if (!removido) {
            throw new RegraDeNegocioException("O produto não está no pedido.");
        }
        descontoPromocional = Dinheiro.ZERO;
    }

    public void aplicarDescontoPromocional(Dinheiro desconto) {
        garantirQuePodeSerAlterado();
        Objects.requireNonNull(desconto, "O desconto promocional é obrigatório.");
        if (desconto.ehNegativo() || desconto.ehMaiorQue(subtotal())) {
            throw new RegraDeNegocioException("O desconto promocional deve estar entre zero e o subtotal do pedido.");
        }
        descontoPromocional = desconto;
    }

    public Dinheiro subtotal() {
        return itens.stream().map(ItemPedido::subtotal).reduce(Dinheiro.ZERO, Dinheiro::somar);
    }

    public Dinheiro total() {
        return subtotal().subtrair(descontoPromocional);
    }

    // ------------------------------------------------------------------ ciclo de vida

    /** Chamado quando o pagamento é quitado: o pedido é "recebido" e pode ser roteado para a produção. */
    public void confirmarPagamento(Instant agora) {
        exigirStatus("confirmar o pagamento", StatusPedido.AGUARDANDO_PAGAMENTO);
        if (itens.isEmpty()) {
            throw new RegraDeNegocioException("Um pedido sem itens não pode ser confirmado.");
        }
        mudarPara(StatusPedido.RECEBIDO, agora, "Pagamento confirmado");
    }

    /** Resultado do roteamento (RN1): se a estação está lotada, o pedido vai para a fila de espera. */
    public void definirRoteamento(boolean filaDeEspera, int minutosEstimados) {
        exigirStatus("definir o roteamento", StatusPedido.RECEBIDO);
        this.emFilaDeEspera = filaDeEspera;
        this.minutosEstimados = minutosEstimados;
    }

    public void iniciarPreparo(Instant agora) {
        exigirStatus("iniciar o preparo", StatusPedido.RECEBIDO);
        if (emFilaDeEspera) {
            throw new RegraDeNegocioException("O pedido está na fila de espera e ainda não pode ser preparado.");
        }
        mudarPara(StatusPedido.EM_PREPARO, agora, "Preparo iniciado");
    }

    public void marcarComoPronto(Instant agora) {
        exigirStatus("marcar como pronto", StatusPedido.EM_PREPARO);
        mudarPara(StatusPedido.PRONTO, agora, "Pedido pronto");
    }

    public void entregar(Instant agora) {
        exigirStatus("entregar", StatusPedido.PRONTO);
        mudarPara(StatusPedido.ENTREGUE, agora, "Pedido entregue");
    }

    // ------------------------------------------------------------------ cancelamento (RN3)

    /**
     * Pedido ainda não pago ou apenas RECEBIDO: cancela na hora, sem custos.
     * Pedido EM_PREPARO: fica pendente e exige aprovação de um gerente.
     */
    public void solicitarCancelamento(Instant agora) {
        switch (status) {
            case AGUARDANDO_PAGAMENTO, RECEBIDO -> cancelar(agora, "Cancelado pelo cliente");
            case EM_PREPARO -> {
                if (cancelamentoPendenteDeAprovacao) {
                    throw new RegraDeNegocioException("O cancelamento já foi solicitado e aguarda aprovação do gerente.");
                }
                cancelamentoPendenteDeAprovacao = true;
            }
            default -> throw new RegraDeNegocioException(
                    "Não é possível cancelar um pedido com status " + status + ".");
        }
    }

    public void aprovarCancelamento(FuncionarioId gerente, Instant agora) {
        Objects.requireNonNull(gerente, "O gerente é obrigatório.");
        if (!cancelamentoPendenteDeAprovacao) {
            throw new RegraDeNegocioException("Não há cancelamento pendente de aprovação.");
        }
        cancelar(agora, "Cancelamento aprovado pelo gerente " + gerente);
    }

    public void negarCancelamento() {
        if (!cancelamentoPendenteDeAprovacao) {
            throw new RegraDeNegocioException("Não há cancelamento pendente de aprovação.");
        }
        cancelamentoPendenteDeAprovacao = false;
    }

    /** Cancelamento decidido pelo sistema (ex.: falta de estoque após o pagamento). */
    public void cancelarPorSistema(String motivo, Instant agora) {
        if (status == StatusPedido.PRONTO || status == StatusPedido.ENTREGUE || status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioException("Não é possível cancelar um pedido com status " + status + ".");
        }
        cancelar(agora, motivo);
    }

    private void cancelar(Instant agora, String observacao) {
        cancelamentoPendenteDeAprovacao = false;
        mudarPara(StatusPedido.CANCELADO, agora, observacao);
    }

    // ------------------------------------------------------------------ consultas

    /** O pedido chegou a ser pago (ficou RECEBIDO em algum momento)? */
    public boolean foiPago() {
        return historico.stream().anyMatch(r -> r.status() == StatusPedido.RECEBIDO);
    }

    /** Código curto que o cliente usa para acompanhar o pedido (8 primeiros caracteres do identificador). */
    public String codigo() { return id.toString().substring(0, 8); }
    public PedidoId id() { return id; }
    public Canal canal() { return canal; }
    public ClienteId clienteId() { return clienteId; }
    public Instant criadoEm() { return criadoEm; }
    public StatusPedido status() { return status; }
    public boolean emFilaDeEspera() { return emFilaDeEspera; }
    public int minutosEstimados() { return minutosEstimados; }
    public boolean cancelamentoPendenteDeAprovacao() { return cancelamentoPendenteDeAprovacao; }
    public Dinheiro descontoPromocional() { return descontoPromocional; }
    public List<ItemPedido> itens() { return Collections.unmodifiableList(itens); }
    public List<RegistroDeStatus> historico() { return Collections.unmodifiableList(historico); }

    // ------------------------------------------------------------------ internos

    private void exigirStatus(String acao, StatusPedido... permitidos) {
        for (StatusPedido permitido : permitidos) {
            if (status == permitido) {
                return;
            }
        }
        throw new RegraDeNegocioException("Não é possível " + acao + " um pedido com status " + status + ".");
    }

    private void mudarPara(StatusPedido novo, Instant agora, String observacao) {
        this.status = novo;
        this.historico.add(new RegistroDeStatus(novo, agora, observacao));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Pedido outro && id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
