package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.model.EstoqueIndisponivelException;
import com.cafeteria.pedido.domain.model.ItemPedido;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.repository.PedidoRepository;
import com.cafeteria.pedido.domain.model.PoliticaDeReserva;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.repository.ProdutoSetorRepository;
import com.cafeteria.pedido.domain.repository.ReservaRepository;
import com.cafeteria.pedido.domain.repository.SetorRepository;
import com.cafeteria.pedido.domain.model.ResultadoDoRoteamento;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.RoteadorDeProducao;
import com.cafeteria.pedido.domain.model.StatusPedido;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Casos de uso do F04 (Pedido Omnichannel). Orquestra o domínio e as portas; as regras ficam no domínio.
 * Classe sem Spring: quem a instancia (e aplica transações) é a configuração do módulo web.
 */
@Transactional
public class PedidoServico {

    private final PedidoRepository pedidos;
    private final EstacaoRepository estacoes;
    private final SetorRepository setores;
    private final ProdutoSetorRepository vinculos;
    private final ReservaRepository reservas;
    private final PortaDeCardapio cardapio;
    private final PortaDeEstoque estoque;
    private final PortaDeNotificacao notificacao;
    private final RoteadorDeProducao roteador;
    private final PoliticaDeReserva politicaDeReserva;
    private final PublicadorDeStatusDePedido publicador;
    private final Clock relogio;

    public PedidoServico(PedidoRepository pedidos, EstacaoRepository estacoes, SetorRepository setores,
                         ProdutoSetorRepository vinculos, ReservaRepository reservas,
                         PortaDeCardapio cardapio, PortaDeEstoque estoque, PortaDeNotificacao notificacao,
                         RoteadorDeProducao roteador, PoliticaDeReserva politicaDeReserva,
                         PublicadorDeStatusDePedido publicador, Clock relogio) {
        this.pedidos = pedidos;
        this.estacoes = estacoes;
        this.setores = setores;
        this.vinculos = vinculos;
        this.reservas = reservas;
        this.cardapio = cardapio;
        this.estoque = estoque;
        this.notificacao = notificacao;
        this.roteador = roteador;
        this.politicaDeReserva = politicaDeReserva;
        this.publicador = publicador;
        this.relogio = relogio;
    }

    // ------------------------------------------------------------------ consulta

    public Pedido buscar(PedidoId id) {
        return pedidos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + id));
    }

    public List<Pedido> listarPorStatus(StatusPedido status) {
        return pedidos.listarPorStatus(status);
    }

    /**
     * F04.7: o cliente acompanha o pedido pelo código curto (início do identificador, sem diferenciar maiúsculas).
     * Exige pelo menos 6 caracteres e um único pedido correspondente.
     */
    @Transactional(readOnly = true)
    public Pedido buscarPorCodigo(String codigo) {
        String procurado = codigo == null ? "" : codigo.trim().toLowerCase();
        if (procurado.length() < 6) {
            throw new RegraDeNegocioException("Informe o código do pedido (pelo menos 6 caracteres).");
        }
        List<Pedido> achados = new ArrayList<>();
        for (StatusPedido status : StatusPedido.values()) {
            pedidos.listarPorStatus(status).stream()
                    .filter(p -> p.codigo().startsWith(procurado))
                    .forEach(achados::add);
        }
        if (achados.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhum pedido com o código " + codigo.trim() + ".");
        }
        if (achados.size() > 1) {
            throw new RegraDeNegocioException("Mais de um pedido tem esse código. Digite mais caracteres.");
        }
        return achados.get(0);
    }

    // ------------------------------------------------------------------ montagem do pedido

    public Pedido iniciar(Canal canal, ClienteId clienteId) {
        return pedidos.salvar(Pedido.novo(canal, clienteId, agora()));
    }

    /** Adiciona um item e reserva o estoque por 10 minutos (RN2). */
    public Pedido adicionarItem(PedidoId pedidoId, ProdutoId produtoId, int quantidade) {
        Pedido pedido = buscar(pedidoId);
        pedido.garantirQuePodeSerAlterado();
        ProdutoDoCardapio produto = cardapio.buscar(produtoId)
                .filter(ProdutoDoCardapio::ativo)
                .orElseThrow(() -> new RegraDeNegocioException("O produto não está disponível no cardápio."));

        SetorDeProducao setor = setorDeProducaoDo(produto);

        int jaNoPedido = pedido.itens().stream()
                .filter(i -> i.produtoId().equals(produtoId)).mapToInt(ItemPedido::quantidade).sum();
        reservar(pedido, produto, jaNoPedido + quantidade);

        pedido.adicionarItem(new ItemPedido(produto.id(), produto.nome(), produto.preco(), quantidade,
                produto.minutosDePreparo(), setor.id()));
        return pedidos.salvar(pedido);
    }

    public Pedido removerItem(PedidoId pedidoId, ProdutoId produtoId) {
        Pedido pedido = buscar(pedidoId);
        pedido.removerItem(produtoId);
        liberarReservasDoProduto(pedidoId, produtoId);
        return pedidos.salvar(pedido);
    }

    public Pedido aplicarDescontoPromocional(PedidoId pedidoId, Dinheiro desconto) {
        Pedido pedido = buscar(pedidoId);
        pedido.aplicarDescontoPromocional(desconto);
        return pedidos.salvar(pedido);
    }

    // ------------------------------------------------------------------ pagamento confirmado

    /**
     * Chamado quando o pagamento foi quitado. Efetiva as reservas (ou tenta reservar de novo se expiraram),
     * dá baixa no estoque, marca o pedido como RECEBIDO e o roteia para a produção (RN1).
     * Se algum item esgotou, lança ItemIndisponivelException sem alterar nada (o checkout estorna, RN4 do F06).
     * noRollbackFor: como nada foi alterado, a transação do checkout NÃO deve ser marcada para rollback,
     * senão o estorno registrado logo em seguida seria desfeito.
     */
    @Transactional(noRollbackFor = ItemIndisponivelException.class)
    public Pedido confirmarPagamento(PedidoId pedidoId) {
        Instant agora = agora();
        Pedido pedido = buscar(pedidoId);
        List<ReservaDeEstoque> doPedido = reservas.listarPorPedido(pedidoId);

        List<ReservaDeEstoque> aConsumir = new ArrayList<>();
        Map<ProdutoId, Integer> quantidades = new LinkedHashMap<>();
        for (ItemPedido item : pedido.itens()) {
            Optional<ReservaDeEstoque> valida = doPedido.stream()
                    .filter(r -> r.produtoId().equals(item.produtoId()))
                    .filter(r -> r.estaAtiva(agora) && r.quantidade() >= item.quantidade())
                    .findFirst();
            if (valida.isPresent()) {
                aConsumir.add(valida.get());
            } else {
                aConsumir.add(reservarDeNovo(pedido, item, agora));
            }
            quantidades.merge(item.produtoId(), item.quantidade(), Integer::sum);
        }

        for (ReservaDeEstoque reserva : aConsumir) {
            reserva.consumir(agora);
            reservas.salvar(reserva);
        }
        estoque.baixarPorVenda(pedidoId, quantidades);

        StatusPedido anterior = pedido.status();
        pedido.confirmarPagamento(agora);
        rotear(pedido, agora);
        pedidos.salvar(pedido);
        publicador.publicar(pedido, anterior);
        return pedido;
    }

    // ------------------------------------------------------------------ produção

    public Pedido iniciarPreparo(PedidoId pedidoId) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.iniciarPreparo(agora());
        pedidos.salvar(pedido);
        publicador.publicar(pedido, anterior);
        return pedido;
    }

    public Pedido marcarComoPronto(PedidoId pedidoId) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.marcarComoPronto(agora());
        removerDasFilas(pedidoId);
        pedidos.salvar(pedido);
        publicador.publicar(pedido, anterior);
        reprocessarFilaDeEspera();
        return pedido;
    }

    public Pedido entregar(PedidoId pedidoId) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.entregar(agora());
        pedidos.salvar(pedido);
        publicador.publicar(pedido, anterior);
        return pedido;
    }

    /** Tenta alocar, em ordem de chegada, os pedidos que estavam na fila de espera. */
    public void reprocessarFilaDeEspera() {
        Instant agora = agora();
        pedidos.listarPorStatus(StatusPedido.RECEBIDO).stream()
                .filter(Pedido::emFilaDeEspera)
                .sorted(Comparator.comparing(Pedido::criadoEm))
                .forEach(pedido -> {
                    rotear(pedido, agora);
                    pedidos.salvar(pedido);
                });
    }

    // ------------------------------------------------------------------ cancelamento (RN3)

    /** Cancela na hora (não pago ou RECEBIDO) ou deixa pendente de aprovação (EM_PREPARO). */
    public Pedido solicitarCancelamento(PedidoId pedidoId) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.solicitarCancelamento(agora());
        return aposCancelamento(pedido, anterior);
    }

    public Pedido aprovarCancelamento(PedidoId pedidoId, FuncionarioId gerente) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.aprovarCancelamento(gerente, agora());
        return aposCancelamento(pedido, anterior);
    }

    public Pedido negarCancelamento(PedidoId pedidoId) {
        Pedido pedido = buscar(pedidoId);
        pedido.negarCancelamento();
        return pedidos.salvar(pedido);
    }

    /** Cancelamento decidido pelo sistema, por exemplo quando um item esgota após o pagamento. */
    public Pedido cancelarPorSistema(PedidoId pedidoId, String motivo) {
        Pedido pedido = buscar(pedidoId);
        StatusPedido anterior = pedido.status();
        pedido.cancelarPorSistema(motivo, agora());
        return aposCancelamento(pedido, anterior);
    }

    private Pedido aposCancelamento(Pedido pedido, StatusPedido anterior) {
        if (pedido.status() == StatusPedido.CANCELADO) {
            liberarRecursos(pedido);
        }
        pedidos.salvar(pedido);
        publicador.publicar(pedido, anterior);
        return pedido;
    }

    // ------------------------------------------------------------------ internos

    /** F04.4: o setor que produz o item vem do vínculo cadastrado, e precisa estar ativo e com estação ativa. */
    private SetorDeProducao setorDeProducaoDo(ProdutoDoCardapio produto) {
        SetorDeProducao setor = vinculos.setorDo(produto.id()).flatMap(setores::buscarPorId)
                .orElseThrow(() -> new RegraDeNegocioException("O produto " + produto.nome()
                        + " ainda não tem setor de produção. Vincule-o a um setor na tela Setores."));
        if (!setor.ativo()) {
            throw new RegraDeNegocioException("O setor " + setor.nome() + " está inativo.");
        }
        boolean temEstacao = estacoes.listarTodas().stream()
                .anyMatch(e -> e.ativa() && e.setorId().equals(setor.id()));
        if (!temEstacao) {
            throw new RegraDeNegocioException("O setor " + setor.nome() + " não tem estação ativa.");
        }
        return setor;
    }

    private void reservar(Pedido pedido, ProdutoDoCardapio produto, int quantidadeTotal) {
        Instant agora = agora();
        int fisico = estoque.quantidadeFisicaDisponivel(produto.id());
        List<ReservaDeEstoque> ativas = reservas.listarAtivasPorProduto(produto.id(), agora);
        // cria a nova reserva primeiro: se não houver estoque, a reserva anterior continua valendo
        ReservaDeEstoque nova = politicaDeReserva.reservar(pedido.id(), produto.id(), quantidadeTotal, fisico, ativas, agora);
        liberarReservasDoProduto(pedido.id(), produto.id());
        reservas.salvar(nova);
    }

    private ReservaDeEstoque reservarDeNovo(Pedido pedido, ItemPedido item, Instant agora) {
        int fisico = estoque.quantidadeFisicaDisponivel(item.produtoId());
        List<ReservaDeEstoque> ativas = reservas.listarAtivasPorProduto(item.produtoId(), agora);
        try {
            return politicaDeReserva.reservar(pedido.id(), item.produtoId(), item.quantidade(), fisico, ativas, agora);
        } catch (EstoqueIndisponivelException e) {
            notificacao.itemIndisponivel(pedido, item.nomeProduto());
            throw new ItemIndisponivelException(item.nomeProduto());
        }
    }

    private void liberarReservasDoProduto(PedidoId pedidoId, ProdutoId produtoId) {
        Instant agora = agora();
        for (ReservaDeEstoque r : reservas.listarPorPedido(pedidoId)) {
            if (r.produtoId().equals(produtoId) && r.estaAtiva(agora)) {
                r.liberar();
                reservas.salvar(r);
            }
        }
    }

    private void rotear(Pedido pedido, Instant agora) {
        removerDasFilas(pedido.id());                 // antes de carregar: evita dados desatualizados
        List<EstacaoDeProducao> todas = estacoes.listarTodas();
        ResultadoDoRoteamento resultado = roteador.rotear(pedido, todas);
        pedido.definirRoteamento(resultado.filaDeEspera(), resultado.minutosEstimados());
        if (resultado.filaDeEspera()) {
            notificacao.novoPrazo(pedido, resultado.minutosEstimados());
            return;
        }
        for (Map.Entry<EstacaoId, Integer> parte : resultado.minutosPorEstacao().entrySet()) {
            EstacaoDeProducao estacao = todas.stream().filter(e -> e.id().equals(parte.getKey())).findFirst()
                    .orElseThrow();
            estacao.enfileirar(pedido.id(), parte.getValue(), agora);
            estacoes.salvar(estacao);
        }
    }

    private void removerDasFilas(PedidoId pedidoId) {
        for (EstacaoDeProducao estacao : estacoes.listarTodas()) {
            if (estacao.remover(pedidoId)) {
                estacoes.salvar(estacao);
            }
        }
    }

    private void liberarRecursos(Pedido pedido) {
        for (ReservaDeEstoque r : reservas.listarPorPedido(pedido.id())) {
            if (r.estaAtiva(agora())) {
                r.liberar();
                reservas.salvar(r);
            }
        }
        removerDasFilas(pedido.id());
        if (pedido.foiPago()) {
            Map<ProdutoId, Integer> quantidades = new LinkedHashMap<>();
            pedido.itens().forEach(i -> quantidades.merge(i.produtoId(), i.quantidade(), Integer::sum));
            estoque.devolverPorCancelamento(pedido.id(), quantidades);
        }
    }

    private Instant agora() {
        return Instant.now(relogio);
    }
}
