package tn.esprit.microservice3.controllers;

import feign.FeignException;
import feign.codec.DecodeException;

import tn.esprit.microservice3.security.ApplicationAccessGuard;
import tn.esprit.microservice3.enums.ApplicationStatus;
import tn.esprit.microservice3.dto.ApplicationRequest;
import tn.esprit.microservice3.dto.StatusUpdateRequest;
import tn.esprit.microservice3.entities.ApplicationStatusHistory;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.services.RentalApplicationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class RentalApplicationController {

    private final RentalApplicationService applicationService;
    private final ApplicationAccessGuard access;

    // Administration : toutes les candidatures
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RentalApplication> getAllApplications() {
        return applicationService.getAllApplications();
    }

    // Deposer une candidature
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT')")
    public RentalApplication submitApplication(
            @Valid @RequestBody ApplicationRequest request,
            JwtAuthenticationToken auth) {

        access.requireSelf(auth, request.getStudentId());

        return applicationService.submitApplication(request);
    }

    // Consulter une candidature
    @GetMapping("/{id}")
    public RentalApplication getApplicationById(
            @PathVariable Long id,
            JwtAuthenticationToken auth) {

        RentalApplication application =
                applicationService.getApplicationById(id);

        access.requireRead(auth, application);

        return application;
    }

    // Consulter les candidatures d'un etudiant
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public List<RentalApplication> getApplicationsByStudent(
            @PathVariable Long studentId,
            JwtAuthenticationToken auth) {

        access.requireStudentRead(auth, studentId);

        return applicationService.getApplicationsByStudent(studentId);
    }

    // Consulter les candidatures d'un logement
    @GetMapping("/housing/{housingId}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public List<RentalApplication> getApplicationsByHousing(
            @PathVariable Long housingId,
            JwtAuthenticationToken auth) {

        access.requireHousingRead(auth, housingId);

        return applicationService.getApplicationsByHousing(housingId);
    }

    // Historique des statuts
    @GetMapping("/{id}/history")
    public List<ApplicationStatusHistory> getHistory(
            @PathVariable Long id,
            JwtAuthenticationToken auth) {

        access.requireRead(
                auth,
                applicationService.getApplicationById(id)
        );

        return applicationService.getHistory(id);
    }

    // Modifier le statut
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public RentalApplication updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            JwtAuthenticationToken auth) {

        access.requireOwner(
                auth,
                applicationService.getApplicationById(id).getHousingId()
        );

        if (request.getStatus() == ApplicationStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seul l'etudiant peut annuler sa candidature"
            );
        }

        return applicationService.updateStatus(
                id,
                request.getStatus()
        );
    }

    // Annuler une candidature
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('STUDENT')")
    public void cancelApplication(
            @PathVariable Long id,
            JwtAuthenticationToken auth) {

        access.requireSelf(
                auth,
                applicationService.getApplicationById(id).getStudentId()
        );

        applicationService.cancelApplication(id);
    }

    // Gestion des erreurs OpenFeign

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> remoteNotFound(
            FeignException.NotFound e) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Profil ou logement introuvable : " + e.getMessage());
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> remoteUnreadable(
            DecodeException e) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body("Reponse illisible : " + e.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> remoteUnavailable(
            FeignException e) {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Microservice profil ou logement indisponible : "
                        + e.getMessage());
    }
}