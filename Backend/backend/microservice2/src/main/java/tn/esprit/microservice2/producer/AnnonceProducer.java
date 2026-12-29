package tn.esprit.microservice2.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AnnonceProducer {

    private final RabbitTemplate rabbitTemplate;

    public AnnonceProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {

        rabbitTemplate.convertAndSend(
                "annonce.publiee.queue",
                message
        );

        System.out.println(
                "Notification envoyee a RabbitMQ : " + message
        );
    }
}