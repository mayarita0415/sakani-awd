
package tn.esprit.microservice1.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;

import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.repositories.ProfileRepository;
import tn.esprit.microservice1.events.ProfileEvent;

import java.util.List;
import java.util.Map;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;

    public ProfileService(ProfileRepository profileRepository,
                          RabbitTemplate rabbitTemplate) {
        this.profileRepository = profileRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    // Publier un événement RabbitMQ
    private void publierEvenement(Profile profile, String routingKey) {
        ProfileEvent event = new ProfileEvent(
                profile.getId(),
                profile.getNom(),
                profile.getPrenom(),
                profile.getEmail(),
                profile.getRole()
        );

        rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
    }

    // Vérifier si l'utilisateur est ADMIN
    private boolean estAdmin(Map<String, Object> realmAccess) {
        if (realmAccess == null) {
            return false;
        }

        Object rolesObject = realmAccess.get("roles");

        if (rolesObject instanceof List<?> roles) {
            return roles.contains("ADMIN");
        }

        return false;
    }

    // Vérifier que l'utilisateur peut modifier ce profil
    private void verifierProprietaire(
            Profile profile,
            String emailConnecte,
            Map<String, Object> realmAccess) {

        if (estAdmin(realmAccess)) {
            return;
        }

        if (emailConnecte == null ||
                !emailConnecte.equalsIgnoreCase(profile.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous ne pouvez modifier que votre propre profil"
            );
        }
    }

    // Ajouter un profil
    public Profile ajouterProfile(Profile profile) {
        Profile savedProfile = profileRepository.save(profile);
        publierEvenement(savedProfile, "profile.created");
        return savedProfile;
    }

    public void publierCreation(Profile profile) {
        publierEvenement(profile, "profile.created");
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
    public Profile modifierProfile(
            Long id,
            Profile nouveauProfile,
            String emailConnecte,
            Map<String, Object> realmAccess) {

        Profile profile = afficherProfile(id);

        verifierProprietaire(profile, emailConnecte, realmAccess);

        // Empêcher un utilisateur non ADMIN de modifier le rôle ou l'email
        if (!estAdmin(realmAccess)) {
            if (nouveauProfile.getRole() != null &&
                    !nouveauProfile.getRole().equals(profile.getRole())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Vous ne pouvez pas modifier votre rôle"
                );
            }

            if (nouveauProfile.getEmail() != null &&
                    !nouveauProfile.getEmail().equalsIgnoreCase(profile.getEmail())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Vous ne pouvez pas modifier votre email"
                );
            }
        }

        profile.setNom(nouveauProfile.getNom());
        profile.setPrenom(nouveauProfile.getPrenom());
        profile.setEmail(nouveauProfile.getEmail());
        profile.setTelephone(nouveauProfile.getTelephone());
        profile.setUniversite(nouveauProfile.getUniversite());
        profile.setVille(nouveauProfile.getVille());

        // Seul ADMIN peut modifier le rôle
        if (estAdmin(realmAccess)) {
            profile.setRole(nouveauProfile.getRole());
        }

        Profile updatedProfile = profileRepository.save(profile);
        publierEvenement(updatedProfile, "profile.updated");

        return updatedProfile;
    }

    // Modifier les préférences de logement
    public Profile modifierHousingPreference(
            Long id,
            HousingPreference preference,
            String emailConnecte,
            Map<String, Object> realmAccess) {

        Profile profile = afficherProfile(id);
        verifierProprietaire(profile, emailConnecte, realmAccess);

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
            Long id,
            LifestylePreference preference,
            String emailConnecte,
            Map<String, Object> realmAccess) {

        Profile profile = afficherProfile(id);
        verifierProprietaire(profile, emailConnecte, realmAccess);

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
