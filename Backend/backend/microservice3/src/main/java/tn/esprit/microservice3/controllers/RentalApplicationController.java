package tn.esprit.microservice3.controllers;

import feign.FeignException;
import feign.codec.DecodeException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice3.dto.ApplicationRequest;
import tn.esprit.microservice3.dto.StatusUpdateRequest;
import tn.esprit.microservice3.entities.ApplicationStatusHistory;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.services.RentalApplicationService;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class RentalApplicationController {

    private final RentalApplicationService applicationService;

    // Deposer une candidature
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalApplication submitApplication(@Valid @RequestBody ApplicationRequest request) {
        return applicationService.submitApplication(request);
    }

    // Consulter une candidature
    @GetMapping("/{id}")
    public RentalApplication getApplicationById(@PathVariable Long id) {
        return applicationService.getApplicationById(id);
    }

    // Consulter les candidatures d'un etudiant
    @GetMapping("/student/{studentId}")
    public List<RentalApplication> getApplicationsByStudent(@PathVariable Long studentId) {
        return applicationService.getApplicationsByStudent(studentId);
    }

    // Candidatures recues pour un logement (cote proprietaire)
    @GetMapping("/housing/{housingId}")
    public List<RentalApplication> getApplicationsByHousing(@PathVariable Long housingId) {
        return applicationService.getApplicationsByHousing(housingId);
    }

    // Historique des statuts
    @GetMapping("/{id}/history")
    public List<ApplicationStatusHistory> getHistory(@PathVariable Long id) {
        return applicationService.getHistory(id);
    }

    // Modifier le statut (accepter / refuser)
    @PatchMapping("/{id}/status")
    public RentalApplication updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(id, request.getStatus());
    }

    // Annuler une candidature
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelApplication(@PathVariable Long id) {
        applicationService.cancelApplication(id);
    }

    // ---------- erreurs des appels Feign (MS1 / MS2) ----------

    // MS1 ou MS2 a repondu 404 -> Feign leve FeignException.NotFound -> 404 (au lieu de 500)
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> remoteNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Profil ou logement introuvable : " + e.getMessage());
    }

    // le service distant a repondu, mais son JSON ne correspond pas a notre DTO -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> remoteUnreadable(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Reponse illisible : " + e.getMessage());
    }

    // MS1 ou MS2 arrete ou absent d'Eureka -> 503 (le plus general : apres les deux autres)
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> remoteUnavailable(FeignException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Microservice profil ou logement indisponible : " + e.getMessage());
    }
}
