
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import tn.esprit.microservice4.events.VisitBookedEvent;

@Component
@RequiredArgsConstructor
public class VisitBookingEventListener {

    private final VisitEventPublisher eventPublisher;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleVisitBooked(VisitBookedEvent event) {

        System.out.println("==================================");
        System.out.println("LISTENER DECLENCHE !");
        System.out.println("Booking ID : " + event.bookingId());

        eventPublisher.publishVisitBooked(event);

        System.out.println("LISTENER TERMINE !");
        System.out.println("==================================");
    }
}
