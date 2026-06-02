package com.faculdade.emailqueue.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da mensageria RabbitMQ.
 *
 * Aqui declaramos os 3 elementos exigidos na atividade:
 *  - uma FILA       (Queue)
 *  - uma EXCHANGE   (DirectExchange)
 *  - uma ROUTING KEY que liga a exchange à fila (Binding)
 *
 * Também configuramos o conversor JSON para que o objeto de mensagem
 * seja serializado/desserializado automaticamente entre producer e consumer.
 */
@Configuration
public class RabbitMQConfig {

    public static final String QUEUE = "email.queue";
    public static final String EXCHANGE = "email.exchange";
    public static final String ROUTING_KEY = "email.routingkey";

    /** Fila durável onde as solicitações de envio ficam aguardando o consumidor. */
    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE, true);
    }

    /** Exchange do tipo direct: roteia mensagens com base na routing key exata. */
    @Bean
    public DirectExchange emailExchange() {
        return new DirectExchange(EXCHANGE);
    }

    /** Binding: conecta a exchange à fila usando a routing key. */
    @Bean
    public Binding emailBinding(Queue emailQueue, DirectExchange emailExchange) {
        return BindingBuilder.bind(emailQueue).to(emailExchange).with(ROUTING_KEY);
    }

    /** Conversor que serializa o payload das mensagens em JSON. */
    @Bean
    public MessageConverter jacksonConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /** RabbitTemplate usado pelo producer, já com o conversor JSON aplicado. */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
