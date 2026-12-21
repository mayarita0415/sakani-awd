
package tn.esprit.microservice4.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.microservice4.DTO.AnnonceDto;

import java.util.List;

@FeignClient(name = "annonce-service")
public interface HousingClient {

    @GetMapping("/api/annonces/logement/{logementId}")
    List<AnnonceDto> getAnnoncesByLogement(
            @PathVariable("logementId") Long logementId
    );
}
