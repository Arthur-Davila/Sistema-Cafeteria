package com.cafeteria.backend.config;

import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.aplicacao.pedido.SetorServico;
import com.cafeteria.backend.simulado.CardapioSimulado;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Na primeira execução cria os setores Bar e Cozinha, uma estação em cada um e liga os produtos do cardápio
 * simulado ao setor que os produz, para o sistema já funcionar. Depois disso tudo é editável na tela Setores.
 */
@Configuration
public class DadosIniciais {

    @Bean
    ApplicationRunner criarSetoresPadrao(SetorServico setores, EstacaoServico estacoes) {
        return args -> {
            if (setores.listar().isEmpty()) {
                SetorDeProducao bar = setores.cadastrar("Bar");
                SetorDeProducao cozinha = setores.cadastrar("Cozinha");
                estacoes.cadastrar("Bar", bar.id());
                estacoes.cadastrar("Cozinha", cozinha.id());
                setores.vincularProduto(CardapioSimulado.CAPPUCCINO.id(), bar.id());
                setores.vincularProduto(CardapioSimulado.ESPRESSO.id(), bar.id());
                setores.vincularProduto(CardapioSimulado.PAO_DE_QUEIJO.id(), cozinha.id());
                setores.vincularProduto(CardapioSimulado.CROISSANT.id(), cozinha.id());
            }
        };
    }
}
