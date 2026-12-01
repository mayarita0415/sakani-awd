
package tn.esprit.microservice4.services;

import tn.esprit.microservice4.entities.VisitSlot;

import java.util.List;

public interface VisitSlotService {

    VisitSlot createSlot(VisitSlot visitSlot);

    List<VisitSlot> getAllSlots();

    VisitSlot getSlotById(Long id);

    VisitSlot updateSlot(Long id, VisitSlot visitSlot);

    VisitSlot cancelSlot(Long id);
}
