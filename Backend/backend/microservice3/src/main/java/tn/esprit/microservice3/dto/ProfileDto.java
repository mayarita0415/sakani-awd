package tn.esprit.microservice3.dto;

import lombok.Data;

/** Vue minimale d'un profil de MS1. */
@Data
public class ProfileDto {
    private Long id;
    private String email;
}
