
package tn.esprit.microservice4.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.enums.VisitStatus;
import tn.esprit.microservice4.services.VisitBookingService;

import java.util.List;

@RestController
@RequestMapping("/visit-bookings")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VisitBookingController {

    private final VisitBookingService visitBookingService;

    // Request a visit
    @PostMapping
    public VisitBooking requestVisit(
            @RequestBody VisitBooking booking) {
        return visitBookingService.requestVisit(booking);
    }

    // Get all bookings
    @GetMapping
    public List<VisitBooking> getAllBookings() {
        return visitBookingService.getAllBookings();
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public VisitBooking getBookingById(@PathVariable Long id) {
        return visitBookingService.getBookingById(id);
    }

    // Get bookings by student
    @GetMapping("/student/{studentId}")
    public List<VisitBooking> getBookingsByStudent(
            @PathVariable String studentId) {
        return visitBookingService.getBookingsByStudent(studentId);
    }

    // Get bookings by slot
    @GetMapping("/slot/{slotId}")
    public List<VisitBooking> getBookingsBySlot(
            @PathVariable Long slotId) {
        return visitBookingService.getBookingsBySlot(slotId);
    }

    // Confirm or reject a booking
    @PutMapping("/{id}/status")
    public VisitBooking updateBookingStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {
        return visitBookingService.updateBookingStatus(
                id, request.getStatus());
    }

    // Cancel a booking
    @DeleteMapping("/{id}")
    public VisitBooking cancelVisit(@PathVariable Long id) {
        return visitBookingService.cancelVisit(id);
    }

    public static class StatusRequest {

        private VisitStatus status;

        public VisitStatus getStatus() {
            return status;
        }

        public void setStatus(VisitStatus status) {
            this.status = status;
        }
    }
}
