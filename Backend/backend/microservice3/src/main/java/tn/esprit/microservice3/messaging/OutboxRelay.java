package tn.esprit.microservice3.messaging;

import tn.esprit.microservice3.entities.OutboxEvent;
import tn.esprit.microservice3.repositories.OutboxEventRepository;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private final OutboxEventRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelayString = "${sakani.messaging.outbox.delay-ms:2000}")
    public void publishPending() {

        for (OutboxEvent event : outboxRepository
                .findTop50ByPublishedAtIsNullOrderByIdAsc()) {

            if (!publish(event)) {
                return;
            }
        }
    }

    private boolean publish(OutboxEvent event) {

        try {

            Message message = MessageBuilder
                    .withBody(
                            event.getPayload().getBytes(StandardCharsets.UTF_8)
                    )
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                    .setMessageId(event.getEventKey())
                    .build();

            CorrelationData correlation =
                    new CorrelationData(event.getEventKey());

            rabbitTemplate.send(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY,
                    message,
                    correlation
            );

            CorrelationData.Confirm confirm =
                    correlation.getFuture().get(5, TimeUnit.SECONDS);

            if (!confirm.isAck() || correlation.getReturned() != null) {

                return failed(
                        event,
                        "Message refuse ou non route : " + confirm.getReason()
                );
            }

            event.setPublishedAt(LocalDateTime.now());

            outboxRepository.save(event);

            log.info(
                    "Publie sur RabbitMQ : {}",
                    event.getEventKey()
            );

            return true;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return failed(event, "Interrompu");

        } catch (Exception e) {

            return failed(event, e.getMessage());
        }
    }

    private boolean failed(OutboxEvent event, String reason) {

        event.setAttempts(event.getAttempts() + 1);

        outboxRepository.save(event);

        log.warn(
                "Publication impossible de {} (essai {}) : {}",
                event.getEventKey(),
                event.getAttempts(),
                reason
        );

        return false;
    }
}