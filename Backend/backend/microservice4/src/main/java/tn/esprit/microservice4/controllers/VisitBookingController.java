
package tn.esprit.microservice4.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // STUDENT : demander une visite
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public VisitBooking requestVisit(
            @RequestBody VisitBooking booking,
            @AuthenticationPrincipal Jwt jwt) {

        return visitBookingService.requestVisit(
                booking, jwt.getSubject());
    }

    // ADMIN : consulter toutes les réservations
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<VisitBooking> getAllBookings() {
        return visitBookingService.getAllBookings();
    }

    // STUDENT / OWNER / ADMIN : consulter une réservation autorisée
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','OWNER','ADMIN')")
    public VisitBooking getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.getBookingById(
                id, jwt.getSubject(), isAdmin(authentication));
    }

    // STUDENT : consulter uniquement ses réservations
    @GetMapping("/my-bookings")
    @PreAuthorize("hasRole('STUDENT')")
    public List<VisitBooking> getMyBookings(
            @AuthenticationPrincipal Jwt jwt) {

        return visitBookingService.getBookingsByStudent(
                jwt.getSubject());
    }

    // OWNER / ADMIN : consulter les réservations d'un créneau
    @GetMapping("/slot/{slotId}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public List<VisitBooking> getBookingsBySlot(
            @PathVariable Long slotId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.getBookingsBySlot(
                slotId, jwt.getSubject(), isAdmin(authentication));
    }

    // OWNER / ADMIN : confirmer ou refuser
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public VisitBooking updateBookingStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.updateBookingStatus(
                id,
                request.getStatus(),
                jwt.getSubject(),
                isAdmin(authentication));
    }

    // STUDENT : annuler sa propre réservation
    // ADMIN : peut également annuler
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public VisitBooking cancelVisit(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.cancelVisit(
                id, jwt.getSubject(), isAdmin(authentication));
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
