package tn.esprit.microservice1.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.microservice1.entities.LifestylePreference;

public interface LifestylePreferenceRepository
        extends JpaRepository<LifestylePreference, Long> {
}