package com.faculdade.emailqueue.consumer;

import com.faculdade.emailqueue.config.RabbitMQConfig;
import com.faculdade.emailqueue.model.MensagemEmail;
import com.faculdade.emailqueue.service.EnvioEmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * CONSUMER: escuta a fila e processa a solicitação de envio.
 *
 * Quando uma mensagem chega na fila, o método anotado com @RabbitListener
 * é acionado automaticamente. Aqui acontece o envio em LOTE: percorremos
 * todos os destinatários e disparamos o e-mail para cada um.
 *
 * Esta é a parte assíncrona: a requisição HTTP já respondeu ao usuário,
 * e o envio ocorre depois, em segundo plano, a partir da fila.
 */
@Component
public class EmailConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailConsumer.class);

    private final EnvioEmailService envioEmailService;

    public EmailConsumer(EnvioEmailService envioEmailService) {
        this.envioEmailService = envioEmailService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consumir(MensagemEmail mensagem) {
        log.info("<< [CONSUMER] Mensagem recebida da fila '{}' | assunto='{}'",
                RabbitMQConfig.QUEUE, mensagem.getAssunto());

        if (mensagem.getDestinatarios() == null || mensagem.getDestinatarios().isEmpty()) {
            log.warn("<< [CONSUMER] Nenhum destinatário na mensagem. Nada a enviar.");
            return;
        }

        int total = mensagem.getDestinatarios().size();
        int enviados = 0;

        // Envio em LOTE: um e-mail por destinatário cadastrado.
        for (String destinatario : mensagem.getDestinatarios()) {
            envioEmailService.enviar(destinatario, mensagem.getAssunto(), mensagem.getCorpo());
            enviados++;
            log.info("<< [CONSUMER] ({}/{}) enviado para {}", enviados, total, destinatario);
        }

        log.info("<< [CONSUMER] Lote concluído: {} e-mail(s) processado(s).", enviados);
    }
}
