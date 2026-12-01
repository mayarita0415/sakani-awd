package tn.esprit.microservice5.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendations")
public class Recommendation {
    @Id
    private String id;
    @Column(nullable = false)
    private String etudiantId;
    private Long logementId;
    private Double score;
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeRecommendation type;

    @PrePersist
    public void beforeInsert() {
        if (id == null || id.isBlank()) id = UUID.randomUUID().toString();
        if (dateCreation == null) dateCreation = LocalDateTime.now();
        if (score == null) score = 0.0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEtudiantId() { return etudiantId; }
    public void setEtudiantId(String etudiantId) { this.etudiantId = etudiantId; }
    public Long getLogementId() { return logementId; }
    public void setLogementId(Long logementId) { this.logementId = logementId; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public TypeRecommendation getType() { return type; }
    public void setType(TypeRecommendation type) { this.type = type; }
}
