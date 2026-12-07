package com.cafeteria.backend.config;

import com.cafeteria.aplicacao.pedido.EstacaoServico;
import com.cafeteria.pedido.domain.model.TipoEstacao;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Cria as estações de produção padrão (Bar e Cozinha) na primeira execução. */
@Configuration
public class DadosIniciais {

    @Bean
    ApplicationRunner criarEstacoesPadrao(EstacaoServico estacoes) {
        return args -> {
            if (estacoes.listar().isEmpty()) {
                estacoes.cadastrar("Bar", TipoEstacao.BAR);
                estacoes.cadastrar("Cozinha", TipoEstacao.COZINHA);
            }
        };
    }
}
