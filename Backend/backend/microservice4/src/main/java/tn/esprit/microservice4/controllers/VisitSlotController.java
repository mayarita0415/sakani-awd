package tn.esprit.microservice4.controllers;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.services.VisitSlotService;

import static tn.esprit.microservice4.security.ProfileIdentity.requireProfileId;

import java.util.List;

@RestController
@RequestMapping("/visit-slots")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VisitSlotController {

    private final VisitSlotService visitSlotService;

    // OWNER : creer un creneau
    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot createSlot(
            @RequestBody VisitSlot visitSlot,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.createSlot(
                visitSlot,
                requireProfileId(jwt)
        );
    }

    // Utilisateurs authentifies : consulter tous les creneaux
    @GetMapping
    public List<VisitSlot> getAllSlots() {

        return visitSlotService.getAllSlots();
    }

    // Utilisateurs authentifies : consulter un creneau
    @GetMapping("/{id}")
    public VisitSlot getSlotById(@PathVariable Long id) {

        return visitSlotService.getSlotById(id);
    }

    // OWNER : modifier un creneau
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot updateSlot(
            @PathVariable Long id,
            @RequestBody VisitSlot visitSlot,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.updateSlot(
                id,
                visitSlot,
                requireProfileId(jwt)
        );
    }

    // OWNER : annuler un creneau
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public VisitSlot cancelSlot(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return visitSlotService.cancelSlot(
                id,
                requireProfileId(jwt)
        );
    }
}