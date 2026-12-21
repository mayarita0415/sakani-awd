package tn.esprit.microservice1.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.microservice1.entities.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}