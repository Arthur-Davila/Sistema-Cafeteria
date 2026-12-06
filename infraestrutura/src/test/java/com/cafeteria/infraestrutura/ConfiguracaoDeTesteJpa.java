package com.cafeteria.infraestrutura;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Configuração usada só nos testes deste módulo. Varre apenas os pacotes de pedido e pagamento, para que os
 * testes não carreguem classes de outros contextos (como o estoque).
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = {
        "com.cafeteria.infraestrutura.persistence.pedido",
        "com.cafeteria.infraestrutura.persistence.pagamento"
})
@EntityScan(basePackages = {
        "com.cafeteria.infraestrutura.persistence.pedido",
        "com.cafeteria.infraestrutura.persistence.pagamento"
})
@EnableJpaRepositories(basePackages = {
        "com.cafeteria.infraestrutura.persistence.pedido",
        "com.cafeteria.infraestrutura.persistence.pagamento"
})
public class ConfiguracaoDeTesteJpa {
}