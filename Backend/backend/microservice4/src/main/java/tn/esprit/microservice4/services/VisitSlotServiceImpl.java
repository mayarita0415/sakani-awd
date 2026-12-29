
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.enums.SlotStatus;
import tn.esprit.microservice4.repositories.VisitSlotRepository;
import tn.esprit.microservice4.clients.HousingClient;
import tn.esprit.microservice4.DTO.AnnonceDto;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VisitSlotServiceImpl implements VisitSlotService {

    private final VisitSlotRepository visitSlotRepository;
    private final HousingClient housingClient;

    @Override
    public VisitSlot createSlot(
            VisitSlot visitSlot,
            String authenticatedOwnerId) {

        if (!visitSlot.getEndTime().isAfter(visitSlot.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        // Vérifier que le logement appartient au propriétaire connecté
        verifyOwnerOfHousing(
                visitSlot.getHousingId(),
                authenticatedOwnerId
        );

        // Ne jamais faire confiance au ownerId envoyé par Postman
        visitSlot.setOwnerId(authenticatedOwnerId);
        visitSlot.setStatus(SlotStatus.AVAILABLE);

        return visitSlotRepository.save(visitSlot);
    }

    @Override
    public List<VisitSlot> getAllSlots() {
        return visitSlotRepository.findAll();
    }

    @Override
    public VisitSlot getSlotById(Long id) {
        return visitSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Visit slot not found with id: " + id
                ));
    }

    @Override
    public VisitSlot updateSlot(
            Long id,
            VisitSlot updatedSlot,
            String authenticatedOwnerId) {

        VisitSlot existingSlot = getSlotById(id);

        // Vérifier que l'utilisateur est le propriétaire du créneau
        requireSlotOwner(existingSlot, authenticatedOwnerId);

        if (existingSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Only available slots can be updated"
            );
        }

        if (!updatedSlot.getEndTime().isAfter(updatedSlot.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        // Vérifier également le logement demandé
        verifyOwnerOfHousing(
                updatedSlot.getHousingId(),
                authenticatedOwnerId
        );

        existingSlot.setHousingId(updatedSlot.getHousingId());
        existingSlot.setStartTime(updatedSlot.getStartTime());
        existingSlot.setEndTime(updatedSlot.getEndTime());

        // L'identité du propriétaire reste celle du JWT
        existingSlot.setOwnerId(authenticatedOwnerId);

        return visitSlotRepository.save(existingSlot);
    }

    @Override
    public VisitSlot cancelSlot(
            Long id,
            String authenticatedOwnerId) {

        VisitSlot slot = getSlotById(id);

        // Vérifier que l'utilisateur est le propriétaire du créneau
        requireSlotOwner(slot, authenticatedOwnerId);

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new IllegalStateException(
                    "Cannot cancel a booked slot"
            );
        }

        slot.setStatus(SlotStatus.CANCELLED);

        return visitSlotRepository.save(slot);
    }

    private void requireSlotOwner(
            VisitSlot slot,
            String authenticatedOwnerId) {

        verifyOwnerOfHousing(
                slot.getHousingId(),
                authenticatedOwnerId
        );

        if (!authenticatedOwnerId.equals(slot.getOwnerId())) {
            throw new AccessDeniedException(
                    "You are not the owner of this visit slot"
            );
        }
    }

    private void verifyOwnerOfHousing(
            Long housingId,
            String authenticatedOwnerId) {

        List<AnnonceDto> annonces =
                housingClient.getAnnoncesByLogement(housingId);

        boolean ownerHasPublishedAnnouncement =
                annonces != null && annonces.stream().anyMatch(annonce ->
                        "PUBLIEE".equalsIgnoreCase(annonce.statut())
                                && authenticatedOwnerId.equals(
                                annonce.proprietaireId()
                        )
                );

        if (!ownerHasPublishedAnnouncement) {
            throw new AccessDeniedException(
                    "You are not authorized to manage visits for this housing"
            );
        }
    }
}
