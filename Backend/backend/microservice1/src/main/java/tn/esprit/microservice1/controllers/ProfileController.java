
package tn.esprit.microservice1.controllers;

import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.services.ProfileService;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    // Ajouter un profil
    @PostMapping
    public Profile ajouterProfile(@RequestBody Profile profile) {
        return profileService.ajouterProfile(profile);
    }

    // Afficher tous les profils
    @GetMapping
    public List<Profile> afficherProfiles() {
        return profileService.afficherProfiles();
    }

    // Afficher un profil par ID
    @GetMapping("/{id}")
    public Profile afficherProfile(@PathVariable Long id) {
        return profileService.afficherProfile(id);
    }

    // Modifier un profil
    @PutMapping("/{id}")
    public Profile modifierProfile(
            @PathVariable Long id,
            @RequestBody Profile profile) {
        return profileService.modifierProfile(id, profile);
    }

    // Supprimer un profil
    @DeleteMapping("/{id}")
    public void supprimerProfile(@PathVariable Long id) {
        profileService.supprimerProfile(id);
    }

    // Modifier les préférences de logement
    @PutMapping("/{id}/housing-preferences")
    public Profile modifierHousingPreference(
            @PathVariable Long id,
            @RequestBody HousingPreference preference) {

        return profileService.modifierHousingPreference(id, preference);
    }

    // Modifier les préférences de mode de vie
    @PutMapping("/{id}/lifestyle-preferences")
    public Profile modifierLifestylePreference(
            @PathVariable Long id,
            @RequestBody LifestylePreference preference) {

        return profileService.modifierLifestylePreference(id, preference);
    }
}
