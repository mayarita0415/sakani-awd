package tn.esprit.microservice3.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.microservice3.config.RabbitMQConfig;

@Service
public class AnnonceConsumer {

    @RabbitListener(queues = RabbitMQConfig.ANNONCE_QUEUE)
    public void recevoirNotification(String message) {

        System.out.println("============================");
        System.out.println("NOUVELLE NOTIFICATION");
        System.out.println("============================");
        System.out.println(message);
        System.out.println("============================");
    }
}
