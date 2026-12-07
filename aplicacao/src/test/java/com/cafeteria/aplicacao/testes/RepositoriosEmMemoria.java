package com.cafeteria.aplicacao.testes;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.pagamento.domain.model.Caixa;
import com.cafeteria.pagamento.domain.model.CaixaId;
import com.cafeteria.pagamento.domain.repository.CaixaRepository;
import com.cafeteria.pagamento.domain.model.Pagamento;
import com.cafeteria.pagamento.domain.repository.PagamentoRepository;
import com.cafeteria.pagamento.domain.model.StatusDoCaixa;
import com.cafeteria.pedido.domain.model.EstacaoDeProducao;
import com.cafeteria.pedido.domain.model.EstacaoId;
import com.cafeteria.pedido.domain.repository.EstacaoRepository;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.repository.PedidoRepository;
import com.cafeteria.pedido.domain.model.ReservaDeEstoque;
import com.cafeteria.pedido.domain.repository.ReservaRepository;
import com.cafeteria.pedido.domain.model.StatusPedido;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Repositórios simples para testar casos de uso e cenários BDD sem banco de dados. */
public final class RepositoriosEmMemoria {

    private RepositoriosEmMemoria() {
    }

    public static class Pedidos implements PedidoRepository {
        private final Map<PedidoId, Pedido> dados = new LinkedHashMap<>();

        @Override
        public Pedido salvar(Pedido pedido) {
            dados.put(pedido.id(), pedido);
            return pedido;
        }

        @Override
        public Optional<Pedido> buscarPorId(PedidoId id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Pedido> listarPorStatus(StatusPedido status) {
            return dados.values().stream().filter(p -> p.status() == status).toList();
        }
    }

    public static class Estacoes implements EstacaoRepository {
        private final Map<EstacaoId, EstacaoDeProducao> dados = new LinkedHashMap<>();

        @Override
        public EstacaoDeProducao salvar(EstacaoDeProducao estacao) {
            dados.put(estacao.id(), estacao);
            return estacao;
        }

        @Override
        public Optional<EstacaoDeProducao> buscarPorId(EstacaoId id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<EstacaoDeProducao> listarTodas() {
            return new ArrayList<>(dados.values());
        }
    }

    public static class Reservas implements ReservaRepository {
        private final List<ReservaDeEstoque> dados = new ArrayList<>();

        @Override
        public ReservaDeEstoque salvar(ReservaDeEstoque reserva) {
            if (!dados.contains(reserva)) {
                dados.add(reserva);
            }
            return reserva;
        }

        @Override
        public List<ReservaDeEstoque> listarPorPedido(PedidoId pedidoId) {
            return dados.stream().filter(r -> r.pedidoId().equals(pedidoId)).toList();
        }

        @Override
        public List<ReservaDeEstoque> listarAtivasPorProduto(ProdutoId produtoId, Instant agora) {
            return dados.stream().filter(r -> r.produtoId().equals(produtoId) && r.estaAtiva(agora)).toList();
        }
    }

    public static class Pagamentos implements PagamentoRepository {
        private final Map<PedidoId, Pagamento> dados = new LinkedHashMap<>();

        @Override
        public Pagamento salvar(Pagamento pagamento) {
            dados.put(pagamento.pedidoId(), pagamento);
            return pagamento;
        }

        @Override
        public Optional<Pagamento> buscarPorPedido(PedidoId pedidoId) {
            return Optional.ofNullable(dados.get(pedidoId));
        }

        @Override
        public List<Pagamento> listarTodos() {
            return new ArrayList<>(dados.values());
        }
    }

    public static class Caixas implements CaixaRepository {
        private final Map<CaixaId, Caixa> dados = new LinkedHashMap<>();

        @Override
        public Caixa salvar(Caixa caixa) {
            dados.put(caixa.id(), caixa);
            return caixa;
        }

        @Override
        public Optional<Caixa> buscarPorId(CaixaId id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public Optional<Caixa> buscarAbertoDoOperador(FuncionarioId operadorId) {
            return dados.values().stream()
                    .filter(c -> c.operadorId().equals(operadorId) && c.status() == StatusDoCaixa.ABERTO)
                    .findFirst();
        }

        @Override
        public List<Caixa> listarTodos() {
            return new ArrayList<>(dados.values());
        }
    }
}
