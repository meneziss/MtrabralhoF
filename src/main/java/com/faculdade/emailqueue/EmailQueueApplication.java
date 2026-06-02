package com.faculdade.emailqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação Spring Boot.
 * Sobe a API REST, a conexão com o RabbitMQ e o banco H2.
 */
@SpringBootApplication
public class EmailQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailQueueApplication.class, args);
    }
}
