
package tn.esprit.microservice4.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.microservice4.entities.VisitSlot;
import tn.esprit.microservice4.services.VisitSlotService;

import java.util.List;

@RestController
@RequestMapping("/visit-slots")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VisitSlotController {

    private final VisitSlotService visitSlotService;

    // Create a visit slot
    @PostMapping
    public VisitSlot createSlot(@RequestBody VisitSlot visitSlot) {
        return visitSlotService.createSlot(visitSlot);
    }

    // Get all visit slots
    @GetMapping
    public List<VisitSlot> getAllSlots() {
        return visitSlotService.getAllSlots();
    }

    // Get slot by ID
    @GetMapping("/{id}")
    public VisitSlot getSlotById(@PathVariable Long id) {
        return visitSlotService.getSlotById(id);
    }

    // Update a visit slot
    @PutMapping("/{id}")
    public VisitSlot updateSlot(
            @PathVariable Long id,
            @RequestBody VisitSlot visitSlot) {
        return visitSlotService.updateSlot(id, visitSlot);
    }

    // Cancel a visit slot
    @DeleteMapping("/{id}")
    public VisitSlot cancelSlot(@PathVariable Long id) {
        return visitSlotService.cancelSlot(id);
    }
}
