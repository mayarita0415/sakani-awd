package tn.esprit.microservice1.services;

import org.springframework.stereotype.Service;
import tn.esprit.microservice1.entities.LifestylePreference;
import tn.esprit.microservice1.repositories.LifestylePreferenceRepository;

import java.util.List;

@Service
public class LifestylePreferenceService {

    private final LifestylePreferenceRepository repository;

    public LifestylePreferenceService(LifestylePreferenceRepository repository) {
        this.repository = repository;
    }

    public LifestylePreference ajouter(LifestylePreference preference) {
        return repository.save(preference);
    }

    public List<LifestylePreference> afficherTous() {
        return repository.findAll();
    }

    public LifestylePreference afficherParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Preference introuvable"));
    }

    public LifestylePreference modifier(Long id, LifestylePreference nouvelle) {
        LifestylePreference ancienne = afficherParId(id);

        ancienne.setAmbiance(nouvelle.getAmbiance());
        ancienne.setTransport(nouvelle.getTransport());
        ancienne.setHabitudes(nouvelle.getHabitudes());
        ancienne.setPreferencesColocation(nouvelle.getPreferencesColocation());

        return repository.save(ancienne);
    }

    public void supprimer(Long id) {
        repository.deleteById(id);
    }
}