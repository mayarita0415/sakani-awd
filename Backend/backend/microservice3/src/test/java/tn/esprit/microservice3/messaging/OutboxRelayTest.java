package tn.esprit.microservice3.messaging;

import tn.esprit.microservice3.entities.OutboxEvent;
import tn.esprit.microservice3.repositories.OutboxEventRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxRelayTest {

    @Mock OutboxEventRepository repository;
    @Mock RabbitTemplate rabbitTemplate;
    @InjectMocks OutboxRelay relay;

    private OutboxEvent pending() {
        OutboxEvent event = OutboxEvent.builder().eventKey("ApplicationAccepted:5").payload("{}").build();
        when(repository.findTop50ByPublishedAtIsNullOrderByIdAsc()).thenReturn(List.of(event));
        return event;
    }

    @Test
    void ack_marksPublished() {
        OutboxEvent event = pending();
        doAnswer(i -> {
            CorrelationData data = i.getArgument(3);
            data.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbitTemplate).send(eq(RabbitMQConfig.EXCHANGE), eq(RabbitMQConfig.ROUTING_KEY),
                any(Message.class), any(CorrelationData.class));

        relay.publishPending();

        assertNotNull(event.getPublishedAt());
    }

    @Test
    void brokerDown_keepsEventForRetry() {
        OutboxEvent event = pending();
        doThrow(new AmqpException("broker arrete")).when(rabbitTemplate)
                .send(any(String.class), any(String.class), any(Message.class), any(CorrelationData.class));

        relay.publishPending();

        assertNull(event.getPublishedAt());
        assertEquals(1, event.getAttempts());
    }
}
