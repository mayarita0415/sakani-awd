package tn.esprit.microservice5.repository;

import tn.esprit.microservice5.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, String> {
    List<Recommendation> findByEtudiantId(String etudiantId);
    List<Recommendation> findByEtudiantIdAndType(String etudiantId, TypeRecommendation type);
    List<Recommendation> findByType(TypeRecommendation type);
}
