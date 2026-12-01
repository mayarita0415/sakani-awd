package tn.esprit.microservice5.service;

import tn.esprit.microservice5.entity.*;
import tn.esprit.microservice5.repository.RecommendationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationService {
    private final RecommendationRepository repository;

    public RecommendationService(RecommendationRepository repository) {
        this.repository = repository;
    }

    public Recommendation create(Recommendation r) { r.setId(null); return repository.save(r); }
    public List<Recommendation> findAll() { return repository.findAll(); }
    public Recommendation findById(String id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recommendation introuvable"));
    }
    public Recommendation update(String id, Recommendation input) {
        Recommendation r = findById(id);
        r.setEtudiantId(input.getEtudiantId());
        r.setLogementId(input.getLogementId());
        r.setScore(input.getScore());
        r.setType(input.getType());
        return repository.save(r);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public List<Recommendation> byStudent(String id) { return repository.findByEtudiantId(id); }
    public List<Recommendation> recommend(String studentId, TypeRecommendation type) {
        return repository.findByEtudiantIdAndType(studentId, type).stream()
                .sorted(Comparator.comparing(Recommendation::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
    public List<Recommendation> rank(String studentId) {
        return repository.findByEtudiantId(studentId).stream()
                .sorted(Comparator.comparing(Recommendation::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
    public List<Recommendation> refresh(String studentId) {
        return rank(studentId);
    }
}
