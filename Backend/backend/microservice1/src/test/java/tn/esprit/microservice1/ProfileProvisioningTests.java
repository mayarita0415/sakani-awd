package tn.esprit.microservice1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice1.entities.Profile;
import tn.esprit.microservice1.repositories.ProfileIdentityLinkRepository;
import tn.esprit.microservice1.repositories.ProfileRepository;
import tn.esprit.microservice1.services.KeycloakProfileSynchronizer;
import tn.esprit.microservice1.services.ProfileProvisioningService;
import tn.esprit.microservice1.services.ProfileService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:profile_provisioning_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false"
})
class ProfileProvisioningTests {
    @Autowired ProfileProvisioningService provisioning;
    @Autowired ProfileRepository profiles;
    @Autowired ProfileIdentityLinkRepository links;
    @MockitoBean KeycloakProfileSynchronizer synchronizer;
    @MockitoBean ProfileService profileService;

    private Jwt user(String subject, String email, boolean verified, List<String> roles) {
        return Jwt.withTokenValue("test-token").header("alg", "RS256")
                .issuer("http://localhost:8099/realms/sakani").subject(subject)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300))
                .claim("email", email).claim("email_verified", verified)
                .claim("given_name", "Alice").claim("family_name", "Test")
                .claim("realm_access", Map.of("roles", roles)).build();
    }

    @Test
    void createsOneProfileAndRetriesSynchronizationIdempotently() {
        String subject = UUID.randomUUID().toString();
        String email = subject + "@example.test";
        Jwt jwt = user(subject, email, true, List.of("ETUDIANT"));
        provisioning.provision(jwt);
        provisioning.provision(jwt);
        Profile profile = profiles.findByEmail(email).orElseThrow();
        assertThat(links.findByIssuerAndSubject("http://localhost:8099/realms/sakani", subject)).isPresent();
        assertThat(profile.getRole()).isEqualTo("ETUDIANT");
        verify(profileService, times(1)).publierCreation(any(Profile.class));
        verify(synchronizer, times(2)).synchronize("http://localhost:8099/realms/sakani", subject, email, profile.getId());
    }

    @Test
    void refusesToAttachLegacyProfileByEmail() {
        String subject = UUID.randomUUID().toString();
        String email = subject + "@example.test";
        Profile existing = profiles.saveAndFlush(new Profile("Ancien", "Profil", email, null, null, null, "ETUDIANT"));
        assertThatThrownBy(() -> provisioning.provision(user(subject, email, true, List.of("ETUDIANT"))))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        assertThat(profiles.findById(existing.getId())).isPresent();
        assertThat(links.findByIssuerAndSubject("http://localhost:8099/realms/sakani", subject)).isEmpty();
        verify(synchronizer, never()).synchronize(anyString(), anyString(), anyString(), anyLong());
    }

    @Test
    void rejectsUnverifiedEmailBeforeCreatingProfile() {
        String subject = UUID.randomUUID().toString();
        String email = subject + "@example.test";
        assertThatThrownBy(() -> provisioning.provision(user(subject, email, false, List.of("ETUDIANT"))))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        assertThat(profiles.findByEmail(email)).isEmpty();
    }

    @Test
    void rejectsAmbiguousRoles() {
        String subject = UUID.randomUUID().toString();
        String email = subject + "@example.test";
        assertThatThrownBy(() -> provisioning.provision(user(subject, email, true, List.of("ETUDIANT", "PROPRIETAIRE"))))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        assertThat(profiles.findByEmail(email)).isEmpty();
    }

    @Test
    void retainsProfileAndRetriesAfterKeycloakFailure() {
        String subject = UUID.randomUUID().toString();
        String email = subject + "@example.test";
        Jwt jwt = user(subject, email, true, List.of("ETUDIANT"));
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))
                .doNothing().when(synchronizer).synchronize(anyString(), anyString(), anyString(), anyLong());
        assertThatThrownBy(() -> provisioning.provision(jwt)).isInstanceOf(ResponseStatusException.class);
        Long originalId = profiles.findByEmail(email).orElseThrow().getId();
        provisioning.provision(jwt);
        assertThat(profiles.findByEmail(email).orElseThrow().getId()).isEqualTo(originalId);
        verify(profileService, times(1)).publierCreation(any(Profile.class));
    }
}


