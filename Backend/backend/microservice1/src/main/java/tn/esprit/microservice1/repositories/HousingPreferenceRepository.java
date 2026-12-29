package tn.esprit.microservice1.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.microservice1.entities.HousingPreference;

public interface HousingPreferenceRepository
        extends JpaRepository<HousingPreference, Long> {
}
