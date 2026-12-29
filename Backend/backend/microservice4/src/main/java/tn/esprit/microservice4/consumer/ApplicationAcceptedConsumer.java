package tn.esprit.microservice4.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplicationAcceptedConsumer {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @PostConstruct
    public void initTable() {

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS accepted_applications (
                    application_id BIGINT PRIMARY KEY,
                    student_id BIGINT NOT NULL,
                    housing_id BIGINT NOT NULL
                )
                """);
    }

    @RabbitListener(bindings = @QueueBinding(

            value = @Queue(
                    value = "application.accepted.visit.queue",
                    durable = "true"
            ),

            exchange = @Exchange(
                    value = "application.exchange",
                    type = ExchangeTypes.TOPIC,
                    durable = "true"
            ),

            key = "application.accepted"
    ))
    public void receiveApplicationAccepted(Message message)
            throws Exception {

        JsonNode event = objectMapper.readTree(message.getBody());

        long applicationId =
                event.path("applicationId").asLong();

        long studentId =
                event.path("studentId").asLong();

        long housingId =
                event.path("housingId").asLong();

        if (
                applicationId <= 0 ||
                        studentId <= 0 ||
                        housingId <= 0
        ) {

            throw new AmqpRejectAndDontRequeueException(
                    "Evenement ApplicationAccepted invalide"
            );
        }

        jdbcTemplate.update("""
                INSERT INTO accepted_applications
                    (application_id, student_id, housing_id)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    application_id = application_id
                """,
                applicationId,
                studentId,
                housingId
        );

        System.out.println("==================================");

        System.out.println(
                "MS4 - ApplicationAccepted recu : " + applicationId
        );

        System.out.println("Student ID : " + studentId);
        System.out.println("Housing ID : " + housingId);

        System.out.println("==================================");
    }
}