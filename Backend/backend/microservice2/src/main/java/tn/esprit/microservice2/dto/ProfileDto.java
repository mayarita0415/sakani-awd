package tn.esprit.microservice2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProfileDto(
        Long id,
        String nom,
        String prenom,
        String role
) {
}