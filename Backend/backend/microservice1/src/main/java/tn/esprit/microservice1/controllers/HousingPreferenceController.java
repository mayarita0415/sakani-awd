
package tn.esprit.microservice1.controllers;

import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.services.HousingPreferenceService;

import java.util.List;

@RestController
@RequestMapping("/api/housing-preferences")
@CrossOrigin(origins = "*")
public class HousingPreferenceController {

    private final HousingPreferenceService service;

    public HousingPreferenceController(HousingPreferenceService service) {
        this.service = service;
    }

    // Ajouter
    @PostMapping
    public HousingPreference ajouter(@RequestBody HousingPreference preference) {
        return service.ajouter(preference);
    }

    // Afficher tout
    @GetMapping
    public List<HousingPreference> afficherTout() {
        return service.afficherTout();
    }

    // Afficher par ID
    @GetMapping("/{id}")
    public HousingPreference afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    // Modifier
    @PutMapping("/{id}")
    public HousingPreference modifier(
            @PathVariable Long id,
            @RequestBody HousingPreference preference) {
        return service.modifier(id, preference);
    }

    // Supprimer
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
