package tn.esprit.microservice5.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matchings")
public class Matching {
    @Id
    private String id;
    @Column(nullable = false)
    private String etudiantId;
    @Column(nullable = false)
    private String colocataireId;
    private Double scoreCompatibilite;
    private Double scoreGlobal;
    private LocalDateTime dateCalcul;

    @OneToMany(mappedBy = "matching", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<CritereMatching> criteres = new ArrayList<>();

    @PrePersist
    public void beforeInsert() {
        if (id == null || id.isBlank()) id = UUID.randomUUID().toString();
        if (dateCalcul == null) dateCalcul = LocalDateTime.now();
        if (scoreCompatibilite == null) scoreCompatibilite = 0.0;
        if (scoreGlobal == null) scoreGlobal = scoreCompatibilite;
    }

    public void addCritere(CritereMatching critere) {
        criteres.add(critere);
        critere.setMatching(this);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEtudiantId() { return etudiantId; }
    public void setEtudiantId(String etudiantId) { this.etudiantId = etudiantId; }
    public String getColocataireId() { return colocataireId; }
    public void setColocataireId(String colocataireId) { this.colocataireId = colocataireId; }
    public Double getScoreCompatibilite() { return scoreCompatibilite; }
    public void setScoreCompatibilite(Double scoreCompatibilite) { this.scoreCompatibilite = scoreCompatibilite; }
    public Double getScoreGlobal() { return scoreGlobal; }
    public void setScoreGlobal(Double scoreGlobal) { this.scoreGlobal = scoreGlobal; }
    public LocalDateTime getDateCalcul() { return dateCalcul; }
    public void setDateCalcul(LocalDateTime dateCalcul) { this.dateCalcul = dateCalcul; }
    public List<CritereMatching> getCriteres() { return criteres; }
    public void setCriteres(List<CritereMatching> criteres) {
        this.criteres.clear();
        if (criteres != null) criteres.forEach(this::addCritere);
    }
}
