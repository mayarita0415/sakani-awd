
package tn.esprit.microservice4.services;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.enums.VisitStatus;

import java.util.List;

public interface VisitBookingService {

    VisitBooking requestVisit(VisitBooking booking, String studentId);

    List<VisitBooking> getAllBookings();

    VisitBooking getBookingById(Long id, String userId, boolean admin);

    List<VisitBooking> getBookingsByStudent(String studentId);

    List<VisitBooking> getBookingsBySlot(
            Long slotId, String userId, boolean admin);

    VisitBooking updateBookingStatus(
            Long id, VisitStatus status, String ownerId, boolean admin);

    VisitBooking cancelVisit(Long id, String studentId, boolean admin);
}
