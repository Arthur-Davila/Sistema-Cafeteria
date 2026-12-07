package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serviço de domínio do roteamento (RN1 do F04): para cada tipo de estação usado pelo pedido escolhe a
 * estação ativa com menor espera. Se a escolhida já passa de 15 minutos de espera, o pedido deve ir para a
 * fila de espera. Não altera nada: só calcula.
 */
public final class RoteadorDeProducao {

    public ResultadoDoRoteamento rotear(Pedido pedido, Collection<EstacaoDeProducao> estacoes) {
        if (pedido.itens().isEmpty()) {
            throw new RegraDeNegocioException("Não há itens para rotear.");
        }
        Map<TipoEstacao, Integer> minutosPorTipo = new EnumMap<>(TipoEstacao.class);
        for (ItemPedido item : pedido.itens()) {
            minutosPorTipo.merge(item.estacao(), item.minutosTotaisDePreparo(), Integer::sum);
        }

        Map<EstacaoId, Integer> alocacao = new LinkedHashMap<>();
        boolean filaDeEspera = false;
        int minutosEstimados = 0;

        for (Map.Entry<TipoEstacao, Integer> parte : minutosPorTipo.entrySet()) {
            TipoEstacao tipo = parte.getKey();
            EstacaoDeProducao escolhida = estacoes.stream()
                    .filter(e -> e.tipo() == tipo && e.ativa())
                    .min(Comparator.comparingInt(EstacaoDeProducao::minutosDeEspera))
                    .orElseThrow(() -> new RegraDeNegocioException("Não há estação ativa para " + tipo + "."));
            if (escolhida.lotada()) {
                filaDeEspera = true;
            }
            minutosEstimados = Math.max(minutosEstimados, escolhida.minutosDeEspera() + parte.getValue());
            alocacao.put(escolhida.id(), parte.getValue());
        }
        return new ResultadoDoRoteamento(filaDeEspera, minutosEstimados, alocacao);
    }
}
