package tn.esprit.microservice1.services;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class KeycloakProfileSynchronizer {
    private final String baseUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final RestClient rest;

    public KeycloakProfileSynchronizer(
            @Value("${sakani.provisioning.keycloak-base-url:http://localhost:8099}") String baseUrl,
            @Value("${sakani.provisioning.keycloak-realm:sakani}") String realm,
            @Value("${sakani.provisioning.client-id:}") String clientId,
            @Value("${sakani.provisioning.client-secret:}") String clientSecret) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    public void validateConfiguration(String issuer, String subject) {
        if (!issuer.equals(baseUrl + "/realms/" + realm)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Emetteur Keycloak non configure pour la synchronisation");
        }
        try {
            if (!UUID.fromString(subject).toString().equals(subject)) throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Identifiant Keycloak invalide");
        }
        if (clientId.isBlank() || clientSecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Compte de synchronisation Keycloak non configure");
        }
    }

    public void synchronize(String issuer, String subject, String email, Long profileId) {
        validateConfiguration(issuer, subject);
        try {
            var form = new LinkedMultiValueMap<String, String>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            Map<?, ?> token = rest.post().uri(baseUrl + "/realms/{realm}/protocol/openid-connect/token", realm)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Map.class);
            if (token == null || !(token.get("access_token") instanceof String accessToken) || accessToken.isBlank()) {
                throw new IllegalStateException("Missing service access token");
            }
            Map<?, ?> user = rest.get().uri(baseUrl + "/admin/realms/{realm}/users/{id}", realm, subject)
                    .headers(h -> h.setBearerAuth(accessToken)).retrieve().body(Map.class);
            if (user == null || !subject.equals(user.get("id")) || !Boolean.TRUE.equals(user.get("emailVerified")) ||
                    !(user.get("email") instanceof String keycloakEmail) || !keycloakEmail.equalsIgnoreCase(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Le compte Keycloak ne correspond pas au profil verifie");
            }
            Map<String, Object> attributes = new LinkedHashMap<>();
            if (user.get("attributes") instanceof Map<?, ?> existing) {
                existing.forEach((key, value) -> { if (key instanceof String name) attributes.put(name, value); });
            }
            Object current = attributes.get("profile_id");
            String expected = profileId.toString();
            if (current instanceof List<?> values && !values.isEmpty()) {
                if (values.size() != 1 || !expected.equals(values.get(0))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Une association Keycloak differente existe deja");
                }
                return;
            }
            if (current != null && !(current instanceof List<?>)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Attribut profile_id Keycloak invalide");
            }
            attributes.put("profile_id", new ArrayList<>(List.of(expected)));
            // Do not write back stale user details such as roles, email or enabled status.
            Map<String, Object> update = Map.of("attributes", attributes);
            rest.put().uri(baseUrl + "/admin/realms/{realm}/users/{id}", realm, subject)
                    .headers(h -> h.setBearerAuth(accessToken)).contentType(MediaType.APPLICATION_JSON)
                    .body(update).retrieve().toBodilessEntity();
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            // Never expose or log the service credentials, bearer token, or Keycloak response.
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Synchronisation Keycloak indisponible");
        }
    }
}


