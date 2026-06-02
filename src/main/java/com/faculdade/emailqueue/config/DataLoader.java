package com.faculdade.emailqueue.config;

import com.faculdade.emailqueue.model.Email;
import com.faculdade.emailqueue.repository.EmailRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Popula o banco com alguns e-mails de exemplo na primeira execução,
 * apenas para facilitar a demonstração. Se já houver registros, não faz nada.
 */
@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner carregarDados(EmailRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Email("Ana Souza", "ana.souza@exemplo.com"));
                repository.save(new Email("Bruno Lima", "bruno.lima@exemplo.com"));
                repository.save(new Email("Carla Dias", "carla.dias@exemplo.com"));
            }
        };
    }
}
