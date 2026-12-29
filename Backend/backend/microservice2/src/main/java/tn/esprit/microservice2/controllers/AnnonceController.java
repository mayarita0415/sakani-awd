
package tn.esprit.microservice2.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice2.dto.AnnonceRequest;
import tn.esprit.microservice2.entities.Annonce;
import tn.esprit.microservice2.enums.StatutAnnonce;
import tn.esprit.microservice2.services.AnnonceService;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
public class AnnonceController {

    private final AnnonceService annonceService;

    // CREATE

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PROPRIETAIRE', 'ADMIN')")
    public Annonce creerAnnonce(
            @Valid @RequestBody AnnonceRequest request) {
        return annonceService.creerAnnonce(request);
    }

    // READ ALL
    @GetMapping
    public List<Annonce> getAllAnnonces() {
        return annonceService.getAllAnnonces();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public Annonce getAnnonceById(@PathVariable Long id) {
        return annonceService.getAnnonceById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROPRIETAIRE', 'ADMIN')")
    public Annonce modifierAnnonce(
            @PathVariable Long id,
            @Valid @RequestBody AnnonceRequest request) {
        return annonceService.modifierAnnonce(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('PROPRIETAIRE', 'ADMIN')")
    public void supprimerAnnonce(@PathVariable Long id) {
        annonceService.supprimerAnnonce(id);
    }

    // PUBLISH
    @PatchMapping("/{id}/publier")
    @PreAuthorize("hasAnyRole('PROPRIETAIRE', 'ADMIN')")
    public Annonce publierAnnonce(@PathVariable Long id) {
        return annonceService.publierAnnonce(id);
    }

    // ARCHIVE
    @PatchMapping("/{id}/archiver")
    @PreAuthorize("hasAnyRole('PROPRIETAIRE', 'ADMIN')")
    public Annonce archiverAnnonce(@PathVariable Long id) {
        return annonceService.archiverAnnonce(id);
    }

    // FILTER BY STATUS
    @GetMapping("/statut/{statut}")
    public List<Annonce> getAnnoncesByStatut(
            @PathVariable StatutAnnonce statut) {
        return annonceService.getAnnoncesByStatut(statut);
    }

    // FILTER BY OWNER
    @GetMapping("/proprietaire/{proprietaireId}")
    public List<Annonce> getAnnoncesByProprietaire(
            @PathVariable String proprietaireId) {
        return annonceService.getAnnoncesByProprietaire(proprietaireId);
    }

    // FILTER BY HOUSING
    @GetMapping("/logement/{logementId}")
    public List<Annonce> getAnnoncesByLogement(
            @PathVariable Long logementId) {
        return annonceService.getAnnoncesByLogement(logementId);
    }
    @Value("${server.port}")
    private String port;

    @GetMapping("/instance")
    public String getInstance() {
        return "Reponse de l'instance sur le port : " + port;
    }
}
