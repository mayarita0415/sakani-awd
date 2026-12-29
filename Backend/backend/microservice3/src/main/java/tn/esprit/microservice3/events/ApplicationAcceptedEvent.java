package tn.esprit.microservice3.events;

import java.time.LocalDateTime;

/** Evenement ApplicationAccepted publie quand une candidature est acceptee (consomme par MS4 et MS5). */
public record ApplicationAcceptedEvent(
        Long applicationId,
        Long studentId,
        Long housingId,
        LocalDateTime occurredAt) {
}
