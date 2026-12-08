package com.cafeteria.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;

@SpringBootApplication(scanBasePackages = "com.cafeteria")
@EnableScheduling
@EntityScan(basePackages = {
        "com.cafeteria.assinatura.domain.model",
        "com.cafeteria.promocoes.domain.model",
        "com.cafeteria.infraestrutura.estoque.persistence",
        "com.cafeteria.estoque.domain.model",
        "com.cafeteria.infraestrutura.persistence",
        "com.cafeteria.cardapio.domain.model",
        "com.cafeteria.infraestrutura.acesso.persistence",
        "com.cafeteria.infraestrutura.compras.persistence"
})
@EnableJpaRepositories(basePackages = {
        "com.cafeteria.infraestrutura.assinatura.persistence",
        "com.cafeteria.infraestrutura.promocoes.persistence",
        "com.cafeteria.infraestrutura.estoque.persistence",
        "com.cafeteria.infraestrutura.persistence",
        "com.cafeteria.infraestrutura.acesso.persistence",
        "com.cafeteria.infraestrutura.compras.persistence"
})
public class CafeteriaApplication {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        SpringApplication.run(CafeteriaApplication.class, args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
            }
        };
    }
}