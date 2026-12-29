package tn.esprit.microservice4.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

public final class ProfileIdentity {

    private ProfileIdentity() {
    }

    public static String requireProfileId(Jwt jwt) {

        String profileId = jwt.getClaimAsString("profile_id");

        try {
            long id = Long.parseLong(profileId);

            if (id > 0) {
                return String.valueOf(id);
            }
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("profile_id invalide ou absent");
        }

        throw new AccessDeniedException("profile_id invalide");
    }
}