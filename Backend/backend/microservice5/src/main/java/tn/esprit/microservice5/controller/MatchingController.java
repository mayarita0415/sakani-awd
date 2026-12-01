package tn.esprit.microservice5.controller;

import tn.esprit.microservice5.entity.Matching;
import tn.esprit.microservice5.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/matchings")
public class MatchingController {
    private final MatchingService service;
    public MatchingController(MatchingService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matching create(@Valid @RequestBody Matching m) { return service.create(m); }

    @GetMapping
    public List<Matching> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Matching one(@PathVariable String id) { return service.findById(id); }

    @PutMapping("/{id}")
    public Matching update(@PathVariable String id, @Valid @RequestBody Matching m) {
        return service.update(id, m);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { service.delete(id); }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Matching> byStudent(@PathVariable String etudiantId) {
        return service.findForStudent(etudiantId);
    }

    @GetMapping("/compatibles/{etudiantId}")
    public List<Matching> trouverColocataires(@PathVariable String etudiantId) {
        return service.trouverColocataires(etudiantId);
    }

    @GetMapping("/compatibilite/{id1}/{id2}")
    public Double calculerCompatibilite(@PathVariable String id1, @PathVariable String id2) {
        return service.calculerCompatibilite(id1, id2);
    }
}
