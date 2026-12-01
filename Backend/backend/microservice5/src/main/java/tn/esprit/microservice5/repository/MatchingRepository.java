package tn.esprit.microservice5.repository;

import tn.esprit.microservice5.entity.Matching;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MatchingRepository extends JpaRepository<Matching, String> {
    List<Matching> findByEtudiantId(String etudiantId);
    List<Matching> findByEtudiantIdOrderByScoreGlobalDesc(String etudiantId);
    Optional<Matching> findByEtudiantIdAndColocataireId(String etudiantId, String colocataireId);
}
