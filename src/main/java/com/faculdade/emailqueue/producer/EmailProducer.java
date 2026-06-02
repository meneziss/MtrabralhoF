package com.faculdade.emailqueue.producer;

import com.faculdade.emailqueue.config.RabbitMQConfig;
import com.faculdade.emailqueue.model.MensagemEmail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * PRODUCER: publica a solicitação de envio na fila do RabbitMQ.
 *
 * Repare que ele NÃO envia e-mail nenhum. Ele apenas coloca a mensagem
 * na exchange com a routing key configurada. Quem realmente envia é o
 * consumidor, garantindo o processamento assíncrono.
 */
@Component
public class EmailProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicar(MensagemEmail mensagem) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                mensagem
        );
        log.info(">> [PRODUCER] Solicitação publicada na fila '{}' | assunto='{}' | {} destinatário(s)",
                RabbitMQConfig.QUEUE, mensagem.getAssunto(),
                mensagem.getDestinatarios() == null ? 0 : mensagem.getDestinatarios().size());
    }
}
