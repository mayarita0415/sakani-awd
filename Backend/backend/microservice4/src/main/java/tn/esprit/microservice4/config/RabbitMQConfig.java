
package tn.esprit.microservice4.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String VISIT_EXCHANGE = "visit.exchange";
    public static final String VISIT_QUEUE = "visit.booked.queue";
    public static final String VISIT_ROUTING_KEY = "visit.booked";

    // 1. Création de l'exchange
    @Bean
    public DirectExchange visitExchange() {
        return new DirectExchange(VISIT_EXCHANGE);
    }

    // 2. Création de la queue durable
    @Bean
    public Queue visitBookedQueue() {
        return QueueBuilder.durable(VISIT_QUEUE).build();
    }

    // 3. Liaison entre la queue et l'exchange
    @Bean
    public Binding visitBinding(
            Queue visitBookedQueue,
            DirectExchange visitExchange) {

        return BindingBuilder
                .bind(visitBookedQueue)
                .to(visitExchange)
                .with(VISIT_ROUTING_KEY);
    }

    // 4. Conversion des événements Java en JSON
    @Bean
    public MessageConverter jackson2JsonMessageConverter(
            ObjectMapper objectMapper) {

        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
