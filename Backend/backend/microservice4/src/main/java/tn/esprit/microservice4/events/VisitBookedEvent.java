
package tn.esprit.microservice4.events;

import java.time.LocalDateTime;

public record VisitBookedEvent(
        String eventType,
        Long bookingId,
        Long slotId,
        String studentId,
        Long housingId,
        String ownerId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime requestedAt,
        LocalDateTime confirmedAt
) {
}
