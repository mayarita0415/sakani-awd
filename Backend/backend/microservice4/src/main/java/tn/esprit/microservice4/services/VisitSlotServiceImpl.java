
package tn.esprit.microservice4.services;

import lombok.RequiredArgsConstructor;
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
    public VisitSlot createSlot(VisitSlot visitSlot) {

        if (!visitSlot.getEndTime().isAfter(visitSlot.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        // Communication synchrone avec MS2
        List<AnnonceDto> annonces =
                housingClient.getAnnoncesByLogement(
                        visitSlot.getHousingId()
                );

        // Vérifier qu'une annonce publiée existe
        boolean annoncePubliee = annonces != null &&
                annonces.stream().anyMatch(annonce ->
                        "PUBLIEE".equalsIgnoreCase(annonce.statut())
                );

        if (!annoncePubliee) {
            throw new IllegalArgumentException(
                    "Housing does not have a published announcement"
            );
        }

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
    public VisitSlot updateSlot(Long id, VisitSlot updatedSlot) {
        VisitSlot existingSlot = getSlotById(id);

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

        existingSlot.setHousingId(updatedSlot.getHousingId());
        existingSlot.setOwnerId(updatedSlot.getOwnerId());
        existingSlot.setStartTime(updatedSlot.getStartTime());
        existingSlot.setEndTime(updatedSlot.getEndTime());

        return visitSlotRepository.save(existingSlot);
    }

    @Override
    public VisitSlot cancelSlot(Long id) {
        VisitSlot slot = getSlotById(id);

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new IllegalStateException(
                    "Cannot cancel a booked slot"
            );
        }

        slot.setStatus(SlotStatus.CANCELLED);

        return visitSlotRepository.save(slot);
    }
}
