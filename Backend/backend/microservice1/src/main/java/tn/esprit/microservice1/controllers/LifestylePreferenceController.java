
package tn.esprit.microservice1.controllers;

import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.services.LifestylePreferenceService;

import java.util.List;

@RestController
@RequestMapping("/api/lifestyle-preferences")
@CrossOrigin(origins = "*")
public class LifestylePreferenceController {

    private final LifestylePreferenceService service;

    public LifestylePreferenceController(LifestylePreferenceService service) {
        this.service = service;
    }

    // Ajouter une préférence
    @PostMapping
    public LifestylePreference ajouter(@RequestBody LifestylePreference preference) {
        return service.ajouter(preference);
    }

    // Afficher toutes les préférences
    @GetMapping
    public List<LifestylePreference> afficherTous() {
        return service.afficherTous();
    }

    // Afficher une préférence par ID
    @GetMapping("/{id}")
    public LifestylePreference afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    // Modifier une préférence
    @PutMapping("/{id}")
    public LifestylePreference modifier(
            @PathVariable Long id,
            @RequestBody LifestylePreference preference) {
        return service.modifier(id, preference);
    }

    // Supprimer une préférence
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
