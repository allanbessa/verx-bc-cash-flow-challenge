package com.cashflow.lancamentos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada do microsserviço de lançamentos financeiros.
 */
@SpringBootApplication
public class LancamentosApplication {

    /**
     * Inicializa a aplicação e o contexto do Spring Boot.
     *
     * @param args argumentos de inicialização da aplicação
     */
    public static void main(String[] args) {
        SpringApplication.run(LancamentosApplication.class, args);
    }
}