
package tn.esprit.microservice4.services;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.enums.VisitStatus;

import java.util.List;

public interface VisitBookingService {

    VisitBooking requestVisit(VisitBooking booking);

    List<VisitBooking> getAllBookings();

    VisitBooking getBookingById(Long id);

    List<VisitBooking> getBookingsByStudent(String studentId);

    List<VisitBooking> getBookingsBySlot(Long slotId);

    VisitBooking updateBookingStatus(Long id, VisitStatus status);

    VisitBooking cancelVisit(Long id);
}
