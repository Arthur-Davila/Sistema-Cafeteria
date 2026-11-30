package com.cafeteria.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.cafeteria.backend",
        "com.cafeteria.infraestrutura",
        "com.cafeteria.aplicacao"
})
@EnableJpaRepositories(basePackages = "com.cafeteria.infraestrutura.persistence")
@EntityScan(basePackages = "com.cafeteria.estoque.domain.model")
public class CafeteriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(CafeteriaApplication.class, args);
    }
}