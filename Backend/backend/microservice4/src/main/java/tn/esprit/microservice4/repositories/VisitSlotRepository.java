
package tn.esprit.microservice4.repositories;

import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.enums.SlotStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitSlotRepository
        extends JpaRepository<VisitSlot, Long> {

    // Find slots by housing
    List<VisitSlot> findByHousingId(Long housingId);

    // Find slots by owner
    List<VisitSlot> findByOwnerId(String ownerId);

    // Find slots by status
    List<VisitSlot> findByStatus(SlotStatus status);

    // Find available slots
    List<VisitSlot> findByStatusAndHousingId(
            SlotStatus status,
            Long housingId
    );
}
