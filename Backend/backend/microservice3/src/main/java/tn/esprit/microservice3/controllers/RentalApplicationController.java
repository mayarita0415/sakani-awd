
package tn.esprit.microservice3.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice3.dto.ApplicationRequest;
import tn.esprit.microservice3.dto.StatusUpdateRequest;
import tn.esprit.microservice3.entities.ApplicationStatusHistory;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.services.RentalApplicationService;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
public class RentalApplicationController {

    private final RentalApplicationService applicationService;

    @GetMapping("/hello")
    public String hello() {
        return "Microservice3 Candidature fonctionne correctement !";
    }
    // Déposer une candidature
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalApplication submitApplication(
            @Valid @RequestBody ApplicationRequest request) {
        return applicationService.submitApplication(request);
    }

    // Consulter une candidature
    @GetMapping("/{id}")
    public RentalApplication getApplicationById(@PathVariable Long id) {
        return applicationService.getApplicationById(id);
    }

    // Consulter les candidatures d'un étudiant
    @GetMapping("/student/{studentId}")
    public List<RentalApplication> getApplicationsByStudent(
            @PathVariable Long studentId) {
        return applicationService.getApplicationsByStudent(studentId);
    }

    // Candidatures reçues pour un logement
    @GetMapping("/housing/{housingId}")
    public List<RentalApplication> getApplicationsByHousing(
            @PathVariable Long housingId) {
        return applicationService.getApplicationsByHousing(housingId);
    }

    // Historique des statuts
    @GetMapping("/{id}/history")
    public List<ApplicationStatusHistory> getHistory(@PathVariable Long id) {
        return applicationService.getHistory(id);
    }

    // Modifier le statut (accepter / refuser)
    @PatchMapping("/{id}/status")
    public RentalApplication updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(id, request.getStatus());
    }

    // Annuler une candidature
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelApplication(@PathVariable Long id) {
        applicationService.cancelApplication(id);
    }
}
