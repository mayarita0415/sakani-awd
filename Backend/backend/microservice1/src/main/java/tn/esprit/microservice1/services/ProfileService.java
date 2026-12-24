
package tn.esprit.microservice1.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.repositories.ProfileRepository;

import java.util.List;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    // Ajouter un profil
    public Profile ajouterProfile(Profile profile) {
        return profileRepository.save(profile);
    }

    // Afficher tous les profils
    public List<Profile> afficherProfiles() {
        return profileRepository.findAll();
    }

    // Afficher un profil par ID
    public Profile afficherProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profil introuvable"
                ));
    }

    // Modifier un profil
    public Profile modifierProfile(Long id, Profile nouveauProfile) {
        Profile profile = afficherProfile(id);

        profile.setNom(nouveauProfile.getNom());
        profile.setPrenom(nouveauProfile.getPrenom());
        profile.setEmail(nouveauProfile.getEmail());
        profile.setTelephone(nouveauProfile.getTelephone());
        profile.setUniversite(nouveauProfile.getUniversite());
        profile.setVille(nouveauProfile.getVille());
        profile.setRole(nouveauProfile.getRole());

        return profileRepository.save(profile);
    }

    // Modifier les préférences de logement
    public Profile modifierHousingPreference(
            Long id, HousingPreference preference) {

        Profile profile = afficherProfile(id);

        if (profile.getHousingPreference() == null) {
            profile.setHousingPreference(preference);
        } else {
            HousingPreference existing = profile.getHousingPreference();

            existing.setBudgetMinimum(preference.getBudgetMinimum());
            existing.setBudgetMaximum(preference.getBudgetMaximum());
            existing.setVillePreferee(preference.getVillePreferee());
            existing.setTypeLogement(preference.getTypeLogement());
        }

        return profileRepository.save(profile);
    }

    // Modifier les préférences de mode de vie
    public Profile modifierLifestylePreference(
            Long id, LifestylePreference preference) {

        Profile profile = afficherProfile(id);

        if (profile.getLifestylePreference() == null) {
            profile.setLifestylePreference(preference);
        } else {
            LifestylePreference existing = profile.getLifestylePreference();

            existing.setAmbiance(preference.getAmbiance());
            existing.setTransport(preference.getTransport());
            existing.setHabitudes(preference.getHabitudes());
            existing.setPreferencesColocation(
                    preference.getPreferencesColocation()
            );
        }

        return profileRepository.save(profile);
    }

    // Supprimer un profil
    public void supprimerProfile(Long id) {
        if (!profileRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profil introuvable"
            );
        }

        profileRepository.deleteById(id);
    }
}
