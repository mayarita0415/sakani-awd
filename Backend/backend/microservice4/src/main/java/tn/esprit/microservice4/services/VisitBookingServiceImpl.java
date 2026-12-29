
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.microservice4.entities.VisitBooking;
import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.enums.VisitStatus;
import tn.esprit.microservice4.enums.SlotStatus;
import tn.esprit.microservice4.events.VisitBookedEvent;
import tn.esprit.microservice4.repositories.VisitBookingRepository;
import tn.esprit.microservice4.repositories.VisitSlotRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VisitBookingServiceImpl implements VisitBookingService {

    private final VisitBookingRepository bookingRepository;
    private final VisitSlotRepository slotRepository;
    private final ApplicationEventPublisher eventPublisher;

    // STUDENT : créer une réservation avec son identité JWT
    @Override
    public VisitBooking requestVisit(
            VisitBooking booking, String studentId) {

        if (booking.getSlotId() == null) {
            throw new IllegalArgumentException("Slot ID is required");
        }

        VisitSlot slot = getSlot(booking.getSlotId());

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "This slot is not available");
        }

        List<VisitStatus> activeStatuses = List.of(
                VisitStatus.PENDING,
                VisitStatus.CONFIRMED
        );

        boolean alreadyBooked =
                bookingRepository.existsBySlotIdAndStatusIn(
                        slot.getId(), activeStatuses);

        if (alreadyBooked) {
            throw new IllegalStateException(
                    "This slot already has an active booking");
        }

        // Ne jamais faire confiance au studentId envoyé par le client
        booking.setStudentId(studentId);
        booking.setStatus(VisitStatus.PENDING);
        booking.setRequestedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    // ADMIN uniquement : le contrôleur protège cette méthode
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Vérifier que l'utilisateur est autorisé à consulter la réservation
    @Override
    @Transactional(readOnly = true)
    public VisitBooking getBookingById(
            Long id, String userId, boolean admin) {

        VisitBooking booking = getBooking(id);

        if (admin) {
            return booking;
        }

        VisitSlot slot = getSlot(booking.getSlotId());

        boolean isStudent = userId.equals(booking.getStudentId());
        boolean isOwner = userId.equals(slot.getOwnerId());

        if (!isStudent && !isOwner) {
            throw new AccessDeniedException(
                    "You are not allowed to access this booking");
        }

        return booking;
    }

    // STUDENT : uniquement ses propres réservations
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getBookingsByStudent(String studentId) {
        return bookingRepository.findByStudentId(studentId);
    }

    // OWNER : uniquement les réservations de ses créneaux
    @Override
    @Transactional(readOnly = true)
    public List<VisitBooking> getBookingsBySlot(
            Long slotId, String userId, boolean admin) {

        VisitSlot slot = getSlot(slotId);

        if (!admin && !userId.equals(slot.getOwnerId())) {
            throw new AccessDeniedException(
                    "You are not the owner of this slot");
        }

        return bookingRepository.findBySlotId(slotId);
    }

    // OWNER : confirmer ou refuser les réservations de ses créneaux
    @Override
    public VisitBooking updateBookingStatus(
            Long id,
            VisitStatus status,
            String ownerId,
            boolean admin) {

        VisitBooking booking = getBooking(id);
        VisitSlot slot = getSlot(booking.getSlotId());

        if (!admin && !ownerId.equals(slot.getOwnerId())) {
            throw new AccessDeniedException(
                    "You are not the owner of this slot");
        }

        if (booking.getStatus() != VisitStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can change status");
        }

        if (status != VisitStatus.CONFIRMED
                && status != VisitStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Only CONFIRMED or REJECTED statuses are allowed");
        }

        if (status == VisitStatus.CONFIRMED) {

            if (slot.getStatus() != SlotStatus.AVAILABLE) {
                throw new IllegalStateException(
                        "This slot is no longer available");
            }

            slot.setStatus(SlotStatus.BOOKED);
            slotRepository.save(slot);
        }

        booking.setStatus(status);
        VisitBooking savedBooking = bookingRepository.save(booking);

        // Publier l'événement uniquement après confirmation
        if (status == VisitStatus.CONFIRMED) {

            VisitBookedEvent event = new VisitBookedEvent(
                    "VisitBooked",
                    savedBooking.getId(),
                    slot.getId(),
                    savedBooking.getStudentId(),
                    slot.getHousingId(),
                    slot.getOwnerId(),
                    slot.getStartTime(),
                    slot.getEndTime(),
                    savedBooking.getRequestedAt(),
                    LocalDateTime.now()
            );

            eventPublisher.publishEvent(event);
        }

        return savedBooking;
    }

    // STUDENT : annuler uniquement sa réservation
    @Override
    public VisitBooking cancelVisit(
            Long id, String studentId, boolean admin) {

        VisitBooking booking = getBooking(id);

        if (!admin && !studentId.equals(booking.getStudentId())) {
            throw new AccessDeniedException(
                    "You are not allowed to cancel this booking");
        }

        if (booking.getStatus() == VisitStatus.CANCELLED
                || booking.getStatus() == VisitStatus.REJECTED) {
            throw new IllegalStateException(
                    "This booking cannot be cancelled");
        }

        VisitSlot slot = getSlot(booking.getSlotId());

        booking.setStatus(VisitStatus.CANCELLED);

        if (slot.getStatus() == SlotStatus.BOOKED) {
            slot.setStatus(SlotStatus.AVAILABLE);
            slotRepository.save(slot);
        }

        return bookingRepository.save(booking);
    }

    private VisitBooking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }

    private VisitSlot getSlot(Long id) {
        return slotRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Visit slot not found"));
    }
}
