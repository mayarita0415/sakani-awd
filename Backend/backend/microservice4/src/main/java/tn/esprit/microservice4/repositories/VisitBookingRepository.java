
package tn.esprit.microservice4.repositories;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.enums.VisitStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitBookingRepository
        extends JpaRepository<VisitBooking, Long> {

    // Find bookings by slot
    List<VisitBooking> findBySlotId(Long slotId);

    // Find bookings by student
    List<VisitBooking> findByStudentId(String studentId);

    // Find bookings by status
    List<VisitBooking> findByStatus(VisitStatus status);

    // Find bookings by slot and status
    List<VisitBooking> findBySlotIdAndStatus(
            Long slotId,
            VisitStatus status
    );

    // Check if an active booking exists
    boolean existsBySlotIdAndStatusIn(
            Long slotId,
            List<VisitStatus> statuses
    );
}
