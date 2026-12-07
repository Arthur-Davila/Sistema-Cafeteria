package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.ProdutoId;

import java.util.Optional;

/**
 * CONTRATO com o F12 (Cardápio). Enquanto o F12 não existe, a implementação é simulada
 * (cafeteria-web, pacote infraestrutura.simulados).
 */
public interface PortaDeCardapio {

    Optional<ProdutoDoCardapio> buscar(ProdutoId id);
}
