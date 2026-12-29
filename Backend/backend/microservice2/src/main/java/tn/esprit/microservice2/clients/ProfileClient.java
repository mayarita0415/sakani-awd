package tn.esprit.microservice2.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.microservice2.dto.ProfileDto;

@FeignClient(name = "MICROSERVICE1")
public interface ProfileClient {

    @GetMapping("/api/profiles/{id}")
    ProfileDto findById(@PathVariable("id") Long id);
}