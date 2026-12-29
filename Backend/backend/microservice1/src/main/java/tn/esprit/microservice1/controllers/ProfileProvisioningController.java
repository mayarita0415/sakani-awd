package tn.esprit.microservice1.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.microservice1.services.ProfileProvisioningService;

@RestController
@RequestMapping("/api/profiles/me")
public class ProfileProvisioningController {
    private final ProfileProvisioningService service;

    public ProfileProvisioningController(ProfileProvisioningService service) {
        this.service = service;
    }

    @PostMapping("/provision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void provision(@AuthenticationPrincipal Jwt jwt) {
        service.provision(jwt);
    }
}
