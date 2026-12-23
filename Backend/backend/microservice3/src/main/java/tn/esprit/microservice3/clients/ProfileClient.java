package tn.esprit.microservice3.clients;

import tn.esprit.microservice3.dto.ProfileDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Appel synchrone vers MS1 (Profile).
 * Contrat attendu : GET /api/profiles/{id} -> 200 si le profil existe, 404 sinon.
 */
@FeignClient(name = "${sakani.clients.profile.service-name:microservice1}")
public interface ProfileClient {

    @GetMapping("/api/profiles/{id}")
    ProfileDto getProfile(@PathVariable("id") Long id);
}
