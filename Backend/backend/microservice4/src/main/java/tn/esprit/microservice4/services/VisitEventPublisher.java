
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.esprit.microservice4.config.RabbitMQConfig;
import tn.esprit.microservice4.events.VisitBookedEvent;

@Service
@RequiredArgsConstructor
public class VisitEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishVisitBooked(VisitBookedEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.VISIT_EXCHANGE,
                RabbitMQConfig.VISIT_ROUTING_KEY,
                event
        );

        System.out.println(
                "VisitBooked event published for booking ID: "
                        + event.bookingId()
        );
    }
}
