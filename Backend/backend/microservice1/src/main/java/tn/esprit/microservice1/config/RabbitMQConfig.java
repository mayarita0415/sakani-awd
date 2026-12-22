
package tn.esprit.microservice1.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.profile-created-queue}")
    private String profileCreatedQueue;

    @Value("${app.rabbitmq.profile-updated-queue}")
    private String profileUpdatedQueue;

    // Déclaration de l'exchange
    @Bean
    public TopicExchange profileExchange() {
        return new TopicExchange(exchangeName);
    }

    // Queue pour les profils créés
    @Bean
    public Queue profileCreatedQueue() {
        return new Queue(profileCreatedQueue, true);
    }

    // Queue pour les profils modifiés
    @Bean
    public Queue profileUpdatedQueue() {
        return new Queue(profileUpdatedQueue, true);
    }

    // Binding pour profile.created
    @Bean
    public Binding profileCreatedBinding() {
        return BindingBuilder
                .bind(profileCreatedQueue())
                .to(profileExchange())
                .with("profile.created");
    }

    // Binding pour profile.updated
    @Bean
    public Binding profileUpdatedBinding() {
        return BindingBuilder
                .bind(profileUpdatedQueue())
                .to(profileExchange())
                .with("profile.updated");
    }

    // Conversion des objets Java en JSON
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
