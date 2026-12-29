package tn.esprit.microservice3.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class RabbitMQConfig {

    public static final String EXCHANGE = "application.exchange";
    public static final String ROUTING_KEY = "application.accepted";
    public static final String VISIT_QUEUE = "application.accepted.visit.queue";
    public static final String MATCHING_QUEUE = "application.accepted.matching.queue";

    /** Une file durable par consommateur : MS4 et MS5 recoivent chacun leur copie. */
    @Bean
    public Declarables applicationTopology() {
        TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);
        Queue visit = QueueBuilder.durable(VISIT_QUEUE).build();
        Queue matching = QueueBuilder.durable(MATCHING_QUEUE).build();
        return new Declarables(exchange, visit, matching,
                BindingBuilder.bind(visit).to(exchange).with(ROUTING_KEY),
                BindingBuilder.bind(matching).to(exchange).with(ROUTING_KEY));
    }
}
