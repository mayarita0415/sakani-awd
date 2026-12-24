
package tn.esprit.microservice4.DTO;

import java.time.LocalDateTime;

public record AnnonceDto(
        Long id,
        Long logementId,
        String proprietaireId,
        String titre,
        String description,
        String statut,
        LocalDateTime dateCreation,
        LocalDateTime datePublication
) {}
