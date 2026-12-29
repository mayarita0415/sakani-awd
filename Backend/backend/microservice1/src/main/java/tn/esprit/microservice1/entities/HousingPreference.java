
package tn.esprit.microservice1.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "housing_preferences")
public class HousingPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double budgetMinimum;
    private Double budgetMaximum;
    private String villePreferee;
    private String typeLogement;

    public HousingPreference() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getBudgetMinimum() {
        return budgetMinimum;
    }

    public void setBudgetMinimum(Double budgetMinimum) {
        this.budgetMinimum = budgetMinimum;
    }

    public Double getBudgetMaximum() {
        return budgetMaximum;
    }

    public void setBudgetMaximum(Double budgetMaximum) {
        this.budgetMaximum = budgetMaximum;
    }

    public String getVillePreferee() {
        return villePreferee;
    }

    public void setVillePreferee(String villePreferee) {
        this.villePreferee = villePreferee;
    }

    public String getTypeLogement() {
        return typeLogement;
    }

    public void setTypeLogement(String typeLogement) {
        this.typeLogement = typeLogement;
    }
}
