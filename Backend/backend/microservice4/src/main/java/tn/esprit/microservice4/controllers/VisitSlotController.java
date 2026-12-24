
package tn.esprit.microservice4.controllers;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.services.VisitSlotService;

import java.util.List;

@RestController
@RequestMapping("/visit-slots")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VisitSlotController {

    private final VisitSlotService visitSlotService;

    // Create a visit slot - OWNER only
    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot createSlot(
            @RequestBody VisitSlot visitSlot,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.createSlot(
                visitSlot,
                jwt.getSubject()
        );
    }

    // Get all visit slots - authenticated users
    @GetMapping
    public List<VisitSlot> getAllSlots() {
        return visitSlotService.getAllSlots();
    }

    // Get slot by ID - authenticated users
    @GetMapping("/{id}")
    public VisitSlot getSlotById(@PathVariable Long id) {
        return visitSlotService.getSlotById(id);
    }

    // Update a visit slot - OWNER only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot updateSlot(
            @PathVariable Long id,
            @RequestBody VisitSlot visitSlot,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.updateSlot(
                id,
                visitSlot,
                jwt.getSubject()
        );
    }

    // Cancel a visit slot - OWNER only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot cancelSlot(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.cancelSlot(
                id,
                jwt.getSubject()
        );
    }
}
