package tn.esprit.microservice1.services;

import java.util.Collection;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.entities.ProfileIdentityLink;
import tn.esprit.microservice1.repositories.ProfileIdentityLinkRepository;
import tn.esprit.microservice1.repositories.ProfileRepository;

@Service
public class ProfileProvisioningService {
    private final ProfileRepository profiles;
    private final ProfileIdentityLinkRepository links;
    private final ProfileService profileService;
    private final KeycloakProfileSynchronizer keycloak;
    private final TransactionTemplate transactions;

    public ProfileProvisioningService(ProfileRepository profiles, ProfileIdentityLinkRepository links,
            ProfileService profileService, KeycloakProfileSynchronizer keycloak, TransactionTemplate transactions) {
        this.profiles = profiles;
        this.links = links;
        this.profileService = profileService;
        this.keycloak = keycloak;
        this.transactions = transactions;
    }

    public void provision(Jwt jwt) {
        String issuer = jwt.getIssuer() == null ? "" : jwt.getIssuer().toString();
        String subject = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        if (subject == null || email == null || email.isBlank() || !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte avec adresse email verifiee obligatoire");
        }
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        Collection<?> roles = realmAccess != null && realmAccess.get("roles") instanceof Collection<?> found ? found : java.util.List.of();
        boolean student = roles.contains("ETUDIANT");
        boolean owner = roles.contains("PROPRIETAIRE");
        if (student == owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Un seul role ETUDIANT ou PROPRIETAIRE est requis");
        }
        keycloak.validateConfiguration(issuer, subject);
        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");
        String role = student ? "ETUDIANT" : "PROPRIETAIRE";

        try {
            transactions.executeWithoutResult(status -> {
                if (links.findByIssuerAndSubject(issuer, subject).isPresent()) return;
                if (jwt.hasClaim("profile_id")) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Association existante a verifier par un administrateur");
                }
                if (profiles.existsByEmailIgnoreCase(email)) {
                    // Another request may have committed between the first lookup and this one.
                    if (links.findByIssuerAndSubject(issuer, subject).isPresent()) return;
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Profil existant a associer par un administrateur");
                }
                if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Prenom et nom requis dans le compte Keycloak");
                }
                Profile profile = new Profile(lastName.trim(), firstName.trim(), email, null, null, null, role);
                profiles.saveAndFlush(profile);
                links.saveAndFlush(new ProfileIdentityLink(issuer, subject, profile, false));
            });
        } catch (DataIntegrityViolationException ex) {
            // A concurrent request may have committed the same association.
            boolean linked = Boolean.TRUE.equals(transactions.execute(status -> links.findByIssuerAndSubject(issuer, subject).isPresent()));
            if (!linked) throw new ResponseStatusException(HttpStatus.CONFLICT, "Profil existant ou association concurrente a verifier");
        }

        ProvisionedProfile profile = transactions.execute(status -> {
            ProfileIdentityLink link = links.findForUpdate(issuer, subject)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Association de profil introuvable"));
            Profile existing = link.getProfile();
            if (!email.equalsIgnoreCase(existing.getEmail()) || !role.equals(existing.getRole())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Profil et compte Keycloak non concordants");
            }
            String claimedProfile = jwt.getClaimAsString("profile_id");
            if (claimedProfile != null && !claimedProfile.equals(existing.getId().toString())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Attribut profile_id non concordant");
            }
            if (!link.isCreationEventPublished()) {
                profileService.publierCreation(existing);
                link.setCreationEventPublished(true);
                links.save(link);
            }
            return new ProvisionedProfile(existing.getId(), existing.getEmail());
        });
        if (profile == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Provisionnement indisponible");
        keycloak.synchronize(issuer, subject, profile.email(), profile.id());
    }

    private record ProvisionedProfile(Long id, String email) {}
}

