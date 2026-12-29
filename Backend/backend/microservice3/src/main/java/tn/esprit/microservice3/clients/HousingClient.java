package tn.esprit.microservice3.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.microservice3.dto.AnnonceDto;

import java.util.List;

/** Appel synchrone vers MS2 (annonce-service, enregistre dans Eureka). */
@FeignClient(name = "annonce-service")
public interface HousingClient {

    @GetMapping("/api/annonces/logement/{logementId}")
    List<AnnonceDto> getAnnoncesByLogement(@PathVariable("logementId") Long logementId);
}
