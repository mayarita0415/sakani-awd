package tn.esprit.microservice3.events;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingApplicationEventPublisher implements ApplicationEventPublisher {

    @Override
    public void publishApplicationAccepted(ApplicationAcceptedEvent event) {
        log.info("Evenement ApplicationAccepted publie : {}", event);
    }
}
