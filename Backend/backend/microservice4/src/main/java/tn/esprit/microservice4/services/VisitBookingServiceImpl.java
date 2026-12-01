
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.entities.VisitSlot;

import tn.esprit.microservice4.enums.VisitStatus;
import tn.esprit.microservice4.enums.SlotStatus;

import tn.esprit.microservice4.repositories.VisitBookingRepository;
import tn.esprit.microservice4.repositories.VisitSlotRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VisitBookingServiceImpl implements VisitBookingService {

    private final VisitBookingRepository bookingRepository;
    private final VisitSlotRepository slotRepository;

    // Request a visit
    @Override
    public VisitBooking requestVisit(VisitBooking booking) {

        VisitSlot slot = slotRepository.findById(booking.getSlotId())
                .orElseThrow(() ->
                        new RuntimeException("Visit slot not found"));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "This slot is not available"
            );
        }

        List<VisitStatus> activeStatuses = List.of(
                VisitStatus.PENDING,
                VisitStatus.CONFIRMED
        );

        boolean alreadyBooked =
                bookingRepository.existsBySlotIdAndStatusIn(
                        slot.getId(),
                        activeStatuses
                );

        if (alreadyBooked) {
            throw new IllegalStateException(
                    "This slot already has an active booking"
            );
        }

        booking.setStatus(VisitStatus.PENDING);
        booking.setRequestedAt(java.time.LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    // Get all bookings
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get booking by ID
    @Override
    @Transactional(readOnly = true)
    public VisitBooking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }

    // Get bookings by student
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getBookingsByStudent(String studentId) {
        return bookingRepository.findByStudentId(studentId);
    }

    // Get bookings by slot
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getBookingsBySlot(Long slotId) {
        return bookingRepository.findBySlotId(slotId);
    }

    // Confirm or reject a booking
    @Override
    public VisitBooking updateBookingStatus(
            Long id,
            VisitStatus status) {

        VisitBooking booking = getBookingById(id);

        if (booking.getStatus() != VisitStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can change status"
            );
        }

        if (status != VisitStatus.CONFIRMED
                && status != VisitStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Invalid status transition"
            );
        }

        VisitSlot slot = slotRepository.findById(booking.getSlotId())
                .orElseThrow(() ->
                        new RuntimeException("Visit slot not found"));

        if (status == VisitStatus.CONFIRMED) {

            if (slot.getStatus() != SlotStatus.AVAILABLE) {
                throw new IllegalStateException(
                        "This slot is no longer available"
                );
            }

            slot.setStatus(SlotStatus.BOOKED);
            slotRepository.save(slot);
        }

        booking.setStatus(status);

        return bookingRepository.save(booking);
    }

    // Cancel a booking
    @Override
    public VisitBooking cancelVisit(Long id) {

        VisitBooking booking = getBookingById(id);

        if (booking.getStatus() == VisitStatus.CANCELLED
                || booking.getStatus() == VisitStatus.REJECTED) {
            throw new IllegalStateException(
                    "This booking cannot be cancelled"
            );
        }

        VisitSlot slot = slotRepository.findById(booking.getSlotId())
                .orElseThrow(() ->
                        new RuntimeException("Visit slot not found"));

        booking.setStatus(VisitStatus.CANCELLED);

        if (slot.getStatus() == SlotStatus.BOOKED) {
            slot.setStatus(SlotStatus.AVAILABLE);
            slotRepository.save(slot);
        }

        return bookingRepository.save(booking);
    }
}
