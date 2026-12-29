package tn.esprit.microservice3.security;

import tn.esprit.microservice3.clients.HousingClient;
import tn.esprit.microservice3.clients.ProfileClient;
import tn.esprit.microservice3.dto.AnnonceDto;
import tn.esprit.microservice3.dto.ProfileDto;
import tn.esprit.microservice3.entities.RentalApplication;
import feign.FeignException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Controle de propriete : l'identite vient du JWT, jamais du corps de la requete. */
@Component
public class ApplicationAccessGuard {

    private final ProfileClient profileClient;
    private final HousingClient housingClient;
    private final String ownerClaim;

    public ApplicationAccessGuard(ProfileClient profileClient, HousingClient housingClient,
                                  @Value("${sakani.security.owner-claim:sub}") String ownerClaim) {
        this.profileClient = profileClient;
        this.housingClient = housingClient;
        this.ownerClaim = ownerClaim;
    }

    public void requireSelf(JwtAuthenticationToken auth, Long studentId) {
        if (!isSelf(auth, studentId)) {
            throw new AccessDeniedException("Ce profil n'est pas le votre");
        }
    }

    public void requireStudentRead(JwtAuthenticationToken auth, Long studentId) {
        if (hasRole(auth, "ADMIN")) {
            return;
        }
        try {
            requireSelf(auth, studentId);
        } catch (FeignException.NotFound e) {
            throw new AccessDeniedException("Acces refuse");
        }
    }

    public void requireOwner(JwtAuthenticationToken auth, Long housingId) {
        if (!ownsHousing(auth, housingId)) {
            throw new AccessDeniedException("Ce logement n'est pas le votre");
        }
    }

    public void requireHousingRead(JwtAuthenticationToken auth, Long housingId) {
        if (!hasRole(auth, "ADMIN")) {
            requireOwner(auth, housingId);
        }
    }

    public void requireRead(JwtAuthenticationToken auth, RentalApplication application) {
        if (hasRole(auth, "ADMIN")
                || (hasRole(auth, "STUDENT") && isSelf(auth, application.getStudentId()))
                || (hasRole(auth, "OWNER") && ownsHousing(auth, application.getHousingId()))) {
            return;
        }
        throw new AccessDeniedException("Acces refuse");
    }

    /** MS1 n'expose pas l'identifiant Keycloak : on compare l'email verifie du JWT a celui du profil. */
    private boolean isSelf(JwtAuthenticationToken auth, Long studentId) {

        String profileId = auth.getToken().getClaimAsString("profile_id");

        if (studentId == null ||
                profileId == null ||
                !studentId.toString().equals(profileId)) {

            return false;
        }

        ProfileDto profile = profileClient.getProfile(studentId);

        return profile != null && studentId.equals(profile.getId());
    }

    /** Toutes les annonces publiees ou archivees du logement doivent etre au nom de l'appelant. */
    private boolean ownsHousing(JwtAuthenticationToken auth, Long housingId) {
        String ownerId = auth.getToken().getClaimAsString(ownerClaim);
        List<AnnonceDto> annonces = housingClient.getAnnoncesByLogement(housingId);
        if (ownerId == null || annonces == null) {
            return false;
        }
        List<AnnonceDto> official = annonces.stream()
                .filter(a -> !"BROUILLON".equals(a.getStatut()))
                .toList();
        return !official.isEmpty()
                && official.stream().allMatch(a -> ownerId.equals(a.getProprietaireId()));
    }

    private boolean hasRole(JwtAuthenticationToken auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
