package tn.esprit.microservice3.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration("annonceRabbitMQConfig")
public class RabbitMQConfig {

    public static final String ANNONCE_QUEUE =
            "annonce.publiee.queue";

    @Bean
    public Queue annonceQueue() {
        return new Queue(ANNONCE_QUEUE, true);
    }
}