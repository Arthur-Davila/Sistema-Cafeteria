package com.cafeteria.backend.simulado;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.aplicacao.pagamento.PortaDaCarteiraDeFidelidade;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** SIMULAÇÃO do F07 (Fidelidade, de outro integrante): todo cliente começa com R$ 50,00 em pontos. */
public class CarteiraDeFidelidadeSimulada implements PortaDaCarteiraDeFidelidade {

    private static final Dinheiro SALDO_INICIAL = Dinheiro.reais(50);
    private final Map<ClienteId, Dinheiro> saldos = new ConcurrentHashMap<>();

    @Override
    public Dinheiro saldoEmReais(ClienteId clienteId) {
        return saldos.getOrDefault(clienteId, SALDO_INICIAL);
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
