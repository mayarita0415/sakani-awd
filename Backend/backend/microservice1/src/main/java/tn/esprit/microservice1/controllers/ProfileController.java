package tn.esprit.microservice1.controllers;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.services.ProfileService;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    private boolean hasRole(Jwt jwt, String role) {

        Map<String, Object> realmAccess =
                jwt.getClaimAsMap("realm_access");

        return realmAccess != null &&
                realmAccess.get("roles") instanceof Collection<?> roles &&
                roles.contains(role);
    }

    private boolean isAdmin(Jwt jwt) {
        return hasRole(jwt, "ADMIN");
    }

    private void requireOwner(Long id, Jwt jwt) {

        if (isAdmin(jwt)) {
            return;
        }

        String profileId =
                jwt.getClaimAsString("profile_id");

        if (profileId == null ||
                !id.toString().equals(profileId)) {

            throw new AccessDeniedException(
                    "Vous ne pouvez modifier que votre profil"
            );
        }
    }

    // Creer un profil
    @PostMapping
    public Profile ajouterProfile(
            @RequestBody Profile profile,
            @AuthenticationPrincipal Jwt jwt) {

        // Ne pas utiliser les identifiants fournis par le client
        profile.setId(null);

        if (profile.getHousingPreference() != null) {
            profile.getHousingPreference().setId(null);
        }

        if (profile.getLifestylePreference() != null) {
            profile.getLifestylePreference().setId(null);
        }

        if (!isAdmin(jwt)) {

            String email = jwt.getClaimAsString("email");

            if (email == null ||
                    !Boolean.TRUE.equals(
                            jwt.getClaimAsBoolean("email_verified")
                    )) {

                throw new AccessDeniedException(
                        "Adresse email verifiee obligatoire"
                );
            }

            profile.setEmail(email);

            if (hasRole(jwt, "ETUDIANT")) {

                profile.setRole("ETUDIANT");

            } else if (hasRole(jwt, "PROPRIETAIRE")) {

                profile.setRole("PROPRIETAIRE");

            } else {

                throw new AccessDeniedException("Role invalide");
            }
        }

        return profileService.ajouterProfile(profile);
    }

    // Afficher tous les profils
    @GetMapping
    public List<Profile> afficherProfiles() {

        return profileService.afficherProfiles();
    }

    // Afficher un profil
    @GetMapping("/{id}")
    public Profile afficherProfile(@PathVariable Long id) {

        return profileService.afficherProfile(id);
    }

    // Modifier un profil
    @PutMapping("/{id}")
    public Profile modifierProfile(
            @PathVariable Long id,
            @RequestBody Profile profile,
            @AuthenticationPrincipal Jwt jwt) {

        requireOwner(id, jwt);

        if (profile.getEmail() == null) {
            profile.setEmail(
                    profileService.afficherProfile(id).getEmail()
            );
        }

        return profileService.modifierProfile(
                id,
                profile,
                jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }

    // Supprimer un profil
    @DeleteMapping("/{id}")
    public void supprimerProfile(@PathVariable Long id) {

        profileService.supprimerProfile(id);
    }

    // Modifier les preferences de logement
    @PutMapping("/{id}/housing-preferences")
    public Profile modifierHousingPreference(
            @PathVariable Long id,
            @RequestBody HousingPreference preference,
            @AuthenticationPrincipal Jwt jwt) {

        requireOwner(id, jwt);

        preference.setId(null);

        return profileService.modifierHousingPreference(
                id,
                preference,
                jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }

    // Modifier les preferences de mode de vie
    @PutMapping("/{id}/lifestyle-preferences")
    public Profile modifierLifestylePreference(
            @PathVariable Long id,
            @RequestBody LifestylePreference preference,
            @AuthenticationPrincipal Jwt jwt) {

        requireOwner(id, jwt);

        preference.setId(null);

        return profileService.modifierLifestylePreference(
                id,
                preference,
                jwt.getClaimAsString("email"),
                jwt.getClaimAsMap("realm_access")
        );
    }
}