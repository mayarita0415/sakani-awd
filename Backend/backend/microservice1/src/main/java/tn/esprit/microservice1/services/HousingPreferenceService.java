
package tn.esprit.microservice1.services;

import org.springframework.stereotype.Service;
import tn.esprit.microservice1.entities.HousingPreference;
import tn.esprit.microservice1.repositories.HousingPreferenceRepository;

import java.util.List;

@Service
public class HousingPreferenceService {

    private final HousingPreferenceRepository repository;

    public HousingPreferenceService(HousingPreferenceRepository repository) {
        this.repository = repository;
    }

    // Ajouter une préférence de logement
    public HousingPreference ajouter(HousingPreference preference) {
        return repository.save(preference);
    }

    // Afficher toutes les préférences
    public List<HousingPreference> afficherTout() {
        return repository.findAll();
    }

    // Afficher une préférence par ID
    public HousingPreference afficherParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Preference introuvable"));
    }

    // Modifier une préférence
    public HousingPreference modifier(Long id, HousingPreference nouvelle) {
        HousingPreference ancienne = afficherParId(id);

        ancienne.setBudgetMinimum(nouvelle.getBudgetMinimum());
        ancienne.setBudgetMaximum(nouvelle.getBudgetMaximum());
        ancienne.setVillePreferee(nouvelle.getVillePreferee());
        ancienne.setTypeLogement(nouvelle.getTypeLogement());

        return repository.save(ancienne);
    }

    // Supprimer une préférence
    public void supprimer(Long id) {
        repository.deleteById(id);
    }
}
