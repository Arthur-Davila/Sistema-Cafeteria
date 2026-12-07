package com.cafeteria.pedido.domain.model;

import java.util.Map;

/**
 * Resultado do roteamento de um pedido.
 *
 * @param filaDeEspera      true se alguma estação envolvida está lotada
 * @param minutosEstimados  prazo estimado (maior tempo entre as estações envolvidas)
 * @param minutosPorEstacao quantos minutos de preparo cabem a cada estação escolhida
 */
public record ResultadoDoRoteamento(boolean filaDeEspera, int minutosEstimados,
                                    Map<EstacaoId, Integer> minutosPorEstacao) {
}
