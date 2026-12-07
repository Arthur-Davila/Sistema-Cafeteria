package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;

/** CONTRATO com o F07 (Fidelidade): saldo de pontos expresso em reais. */
public interface PortaDaCarteiraDeFidelidade {

    Dinheiro saldoEmReais(ClienteId clienteId);

    void debitar(ClienteId clienteId, Dinheiro valor, String chaveDeIdempotencia);

    void devolver(ClienteId clienteId, Dinheiro valor, String chaveDeIdempotencia);
}
