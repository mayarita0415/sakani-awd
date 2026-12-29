
package tn.esprit.microservice1.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

    @PostMapping
    public Profile ajouterProfile(@RequestBody Profile profile) {
        return profileService.ajouterProfile(profile);
    }

    @GetMapping
    public List<Profile> afficherProfiles() {
        return profileService.afficherProfiles();
    }

    @GetMapping("/{id}")
    public Profile afficherProfile(@PathVariable Long id) {
        return profileService.afficherProfile(id);
    }

    @PutMapping("/{id}")
    public Profile modifierProfile(
            @PathVariable Long id,
            @RequestBody Profile profile,
            @AuthenticationPrincipal Jwt jwt) {

        return profileService.modifierProfile(
                id, profile, jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }

    @DeleteMapping("/{id}")
    public void supprimerProfile(@PathVariable Long id) {
        profileService.supprimerProfile(id);
    }

    @PutMapping("/{id}/housing-preferences")
    public Profile modifierHousingPreference(
            @PathVariable Long id,
            @RequestBody HousingPreference preference,
            @AuthenticationPrincipal Jwt jwt) {

        return profileService.modifierHousingPreference(
                id, preference, jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }

    @PutMapping("/{id}/lifestyle-preferences")
    public Profile modifierLifestylePreference(
            @PathVariable Long id,
            @RequestBody LifestylePreference preference,
            @AuthenticationPrincipal Jwt jwt) {

        return profileService.modifierLifestylePreference(
                id, preference, jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }
}
