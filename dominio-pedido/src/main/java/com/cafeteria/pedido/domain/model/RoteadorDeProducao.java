package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serviço de domínio do roteamento (RN1 do F04): para cada setor usado pelo pedido escolhe a
 * estação ativa do setor com menor espera. Se a escolhida já passa de 15 minutos de espera, o pedido deve ir para a
 * fila de espera. Não altera nada: só calcula.
 */
public final class RoteadorDeProducao {

    public ResultadoDoRoteamento rotear(Pedido pedido, Collection<EstacaoDeProducao> estacoes) {
        if (pedido.itens().isEmpty()) {
            throw new RegraDeNegocioException("Não há itens para rotear.");
        }
        Map<SetorId, Integer> minutosPorSetor = new LinkedHashMap<>();
        for (ItemPedido item : pedido.itens()) {
            minutosPorSetor.merge(item.setor(), item.minutosTotaisDePreparo(), Integer::sum);
        }

        Map<EstacaoId, Integer> alocacao = new LinkedHashMap<>();
        boolean filaDeEspera = false;
        int minutosEstimados = 0;

        for (Map.Entry<SetorId, Integer> parte : minutosPorSetor.entrySet()) {
            SetorId setor = parte.getKey();
            EstacaoDeProducao escolhida = estacoes.stream()
                    .filter(e -> e.setorId().equals(setor) && e.ativa())
                    .min(Comparator.comparingInt(EstacaoDeProducao::minutosDeEspera))
                    .orElseThrow(() -> new RegraDeNegocioException("Não há estação ativa para o setor " + setor + "."));
            if (escolhida.lotada()) {
                filaDeEspera = true;
            }
            minutosEstimados = Math.max(minutosEstimados, escolhida.minutosDeEspera() + parte.getValue());
            alocacao.put(escolhida.id(), parte.getValue());
        }
        return new ResultadoDoRoteamento(filaDeEspera, minutosEstimados, alocacao);
    }
}
