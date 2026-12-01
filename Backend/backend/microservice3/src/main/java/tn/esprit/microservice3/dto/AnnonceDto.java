package tn.esprit.microservice3.dto;

import lombok.Data;

/** Vue minimale d'une annonce de MS2 (annonce-service). */
@Data
public class AnnonceDto {
    private Long id;
    private Long logementId;
    private String proprietaireId;
    private String titre;
    private String statut;
}
