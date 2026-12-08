package com.cafeteria.aplicacao.testes;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.aplicacao.pagamento.PortaDaCarteiraDeFidelidade;
import com.cafeteria.aplicacao.pagamento.PortaDoGatewayDeCartao;
import com.cafeteria.aplicacao.pedido.PortaDeCardapio;
import com.cafeteria.aplicacao.pedido.PortaDeEstoque;
import com.cafeteria.aplicacao.pedido.PortaDeNotificacao;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.pedido.domain.model.Pedido;
import com.cafeteria.pedido.domain.model.StatusPedido;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Dublês das portas que, no sistema real, pertencem a outros contextos ou a sistemas externos. */
public final class PortasFalsas {

    private PortasFalsas() {
    }

    public static class Cardapio implements PortaDeCardapio {
        private final Map<ProdutoId, ProdutoDoCardapio> produtos = new HashMap<>();

        public void adicionar(ProdutoDoCardapio produto) {
            produtos.put(produto.id(), produto);
        }

        @Override
        public Optional<ProdutoDoCardapio> buscar(ProdutoId id) {
            return Optional.ofNullable(produtos.get(id));
        }

        @Override
        public List<ProdutoDoCardapio> listarAtivos() {
            return produtos.values().stream().filter(ProdutoDoCardapio::ativo).toList();
        }
    }

    public static class Estoque implements PortaDeEstoque {
        private final Map<ProdutoId, Integer> fisico = new HashMap<>();
        public final List<String> baixas = new ArrayList<>();
        public final List<String> devolucoes = new ArrayList<>();

        public void definir(ProdutoId produto, int quantidade) {
            fisico.put(produto, quantidade);
        }

        public int quantidade(ProdutoId produto) {
            return fisico.getOrDefault(produto, 0);
        }

        @Override
        public int quantidadeFisicaDisponivel(ProdutoId produtoId) {
            return quantidade(produtoId);
        }

        @Override
        public void baixarPorVenda(PedidoId pedidoId, Map<ProdutoId, Integer> quantidades) {
            quantidades.forEach((produto, qtd) -> fisico.merge(produto, -qtd, Integer::sum));
            baixas.add(pedidoId.toString());
        }

        @Override
        public void devolverPorCancelamento(PedidoId pedidoId, Map<ProdutoId, Integer> quantidades) {
            quantidades.forEach((produto, qtd) -> fisico.merge(produto, qtd, Integer::sum));
            devolucoes.add(pedidoId.toString());
        }
    }

    public static class Notificacao implements PortaDeNotificacao {
        public final List<String> mudancasDeStatus = new ArrayList<>();
        public final List<Integer> novosPrazos = new ArrayList<>();
        public final List<String> itensIndisponiveis = new ArrayList<>();

        @Override
        public void statusAlterado(Pedido pedido, StatusPedido anterior) {
            mudancasDeStatus.add(anterior + "->" + pedido.status());
        }

        @Override
        public void novoPrazo(Pedido pedido, int minutos) {
            novosPrazos.add(minutos);
        }

        @Override
        public void itemIndisponivel(Pedido pedido, String nomeProduto) {
            itensIndisponiveis.add(nomeProduto);
        }
    }

    public static class GatewayDeCartao implements PortaDoGatewayDeCartao {
        public boolean aprovar = true;
        public int autorizacoes = 0;
        public final List<String> estornos = new ArrayList<>();

        @Override
        public Resposta autorizar(Dinheiro valor, String chaveDeIdempotencia) {
            autorizacoes++;
            return aprovar
                    ? new Resposta(true, "ref-" + chaveDeIdempotencia, null)
                    : new Resposta(false, null, "Cartão recusado");
        }

        @Override
        public void estornar(String referencia) {
            estornos.add(referencia);
        }
    }

    public static class CarteiraDeFidelidade implements PortaDaCarteiraDeFidelidade {
        private final Map<ClienteId, Dinheiro> saldos = new HashMap<>();

        public void definirSaldo(ClienteId cliente, Dinheiro saldo) {
            saldos.put(cliente, saldo);
        }

        @Override
        public Dinheiro saldoEmReais(ClienteId clienteId) {
            return saldos.getOrDefault(clienteId, Dinheiro.ZERO);
        }

        @Override
        public void debitar(ClienteId clienteId, Dinheiro valor, String chaveDeIdempotencia) {
            saldos.put(clienteId, saldoEmReais(clienteId).subtrair(valor));
        }

        @Override
        public void devolver(ClienteId clienteId, Dinheiro valor, String chaveDeIdempotencia) {
            saldos.put(clienteId, saldoEmReais(clienteId).somar(valor));
        }
    }
}
