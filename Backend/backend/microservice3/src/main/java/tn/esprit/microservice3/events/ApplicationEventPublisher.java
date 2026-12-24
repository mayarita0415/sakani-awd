package tn.esprit.microservice3.events;

/**
 * Port de publication des evenements asynchrones de MS3.
 * L'implementation par defaut est locale (logs) ; elle peut etre remplacee
 * par une implementation RabbitMQ / Kafka sans toucher a la logique metier.
 */
public interface ApplicationEventPublisher {

    void publishApplicationAccepted(ApplicationAcceptedEvent event);
}
