package tn.esprit.microservice5.controller;

import tn.esprit.microservice5.entity.*;
import tn.esprit.microservice5.service.RecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationService service;
    public RecommendationController(RecommendationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Recommendation create(@Valid @RequestBody Recommendation r) { return service.create(r); }

    @GetMapping
    public List<Recommendation> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Recommendation one(@PathVariable String id) { return service.findById(id); }

    @PutMapping("/{id}")
    public Recommendation update(@PathVariable String id, @Valid @RequestBody Recommendation r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { service.delete(id); }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Recommendation> byStudent(@PathVariable String etudiantId) {
        return service.byStudent(etudiantId);
    }

    @GetMapping("/type/{type}")
    public List<Recommendation> byType(@PathVariable TypeRecommendation type) {
        return service.findAll().stream().filter(r -> r.getType() == type).toList();
    }

    @GetMapping("/etudiant/{etudiantId}/logements")
    public List<Recommendation> logements(@PathVariable String etudiantId) {
        return service.recommend(etudiantId, TypeRecommendation.LOGEMENT);
    }

    @GetMapping("/etudiant/{etudiantId}/colocataires")
    public List<Recommendation> colocataires(@PathVariable String etudiantId) {
        return service.recommend(etudiantId, TypeRecommendation.COLOCATAIRE);
    }

    @PostMapping("/etudiant/{etudiantId}/actualiser")
    public List<Recommendation> actualiser(@PathVariable String etudiantId) {
        return service.refresh(etudiantId);
    }
}
