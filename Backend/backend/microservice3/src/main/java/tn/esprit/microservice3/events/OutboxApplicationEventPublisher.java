package tn.esprit.microservice3.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import tn.esprit.microservice3.entities.OutboxEvent;
import tn.esprit.microservice3.repositories.OutboxEventRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OutboxApplicationEventPublisher implements ApplicationEventPublisher {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishApplicationAccepted(ApplicationAcceptedEvent event) {
        try {
            outboxRepository.save(OutboxEvent.builder()
                    .eventKey("ApplicationAccepted:" + event.applicationId())
                    .payload(objectMapper.writeValueAsString(event))
                    .createdAt(LocalDateTime.now())
                    .build());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Serialisation de l'evenement impossible", e);
        }
    }
}
