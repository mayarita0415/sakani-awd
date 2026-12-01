package tn.esprit.microservice5.service;

import tn.esprit.microservice5.entity.Matching;
import tn.esprit.microservice5.repository.MatchingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class MatchingService {
    private final MatchingRepository repository;

    public MatchingService(MatchingRepository repository) { this.repository = repository; }

    public Matching create(Matching m) {
        m.setId(null);
        if (m.getCriteres() != null) m.getCriteres().forEach(c -> c.setMatching(m));
        return repository.save(m);
    }
    public List<Matching> findAll() { return repository.findAll(); }
    public Matching findById(String id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matching introuvable"));
    }
    public Matching update(String id, Matching input) {
        Matching m = findById(id);
        m.setEtudiantId(input.getEtudiantId());
        m.setColocataireId(input.getColocataireId());
        m.setScoreCompatibilite(input.getScoreCompatibilite());
        m.setScoreGlobal(input.getScoreGlobal());
        m.setCriteres(input.getCriteres());
        return repository.save(m);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public List<Matching> findForStudent(String id) { return repository.findByEtudiantIdOrderByScoreGlobalDesc(id); }
    public List<Matching> trouverColocataires(String id) { return findForStudent(id); }

    // En l'absence des profils externes, cette opération consulte le score enregistré.
    public Double calculerCompatibilite(String id1, String id2) {
        Matching m = repository.findByEtudiantIdAndColocataireId(id1, id2)
                .or(() -> repository.findByEtudiantIdAndColocataireId(id2, id1))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aucun matching enregistré pour ces deux étudiants"));
        return m.getScoreCompatibilite();
    }
}
