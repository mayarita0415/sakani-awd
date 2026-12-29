
package tn.esprit.microservice1.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.microservice1.entities.Profile;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    // Rechercher un profil par son adresse email
    Optional<Profile> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);
}
