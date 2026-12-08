package com.cashflow.consolidacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ponto de entrada do microsserviço de consolidação financeira.
 */
@SpringBootApplication
@EnableScheduling
public class ConsolidacaoApplication {

    /**
     * Inicializa a aplicação e o contexto do Spring Boot.
     *
     * @param args argumentos de inicialização da aplicação
     */
    public static void main(String[] args) {
        SpringApplication.run(ConsolidacaoApplication.class, args);
    }
}