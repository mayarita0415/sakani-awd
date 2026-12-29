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

import static tn.esprit.microservice4.security.ProfileIdentity.requireProfileId;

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
                booking,
                requireProfileId(jwt)
        );
    }

    // ADMIN : consulter toutes les reservations
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<VisitBooking> getAllBookings() {

        return visitBookingService.getAllBookings();
    }

    // STUDENT / OWNER / ADMIN : consulter une reservation
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','OWNER','ADMIN')")
    public VisitBooking getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.getBookingById(
                id,
                isAdmin(authentication) ? null : requireProfileId(jwt),
                isAdmin(authentication)
        );
    }

    // STUDENT : consulter uniquement ses reservations
    @GetMapping("/my-bookings")
    @PreAuthorize("hasRole('STUDENT')")
    public List<VisitBooking> getMyBookings(
            @AuthenticationPrincipal Jwt jwt) {

        return visitBookingService.getBookingsByStudent(
                requireProfileId(jwt)
        );
    }

    // OWNER / ADMIN : consulter les reservations d'un creneau
    @GetMapping("/slot/{slotId}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public List<VisitBooking> getBookingsBySlot(
            @PathVariable Long slotId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.getBookingsBySlot(
                slotId,
                isAdmin(authentication) ? null : requireProfileId(jwt),
                isAdmin(authentication)
        );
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
                isAdmin(authentication) ? null : requireProfileId(jwt),
                isAdmin(authentication)
        );
    }

    // STUDENT / ADMIN : annuler une reservation
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public VisitBooking cancelVisit(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        return visitBookingService.cancelVisit(
                id,
                isAdmin(authentication) ? null : requireProfileId(jwt),
                isAdmin(authentication)
        );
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