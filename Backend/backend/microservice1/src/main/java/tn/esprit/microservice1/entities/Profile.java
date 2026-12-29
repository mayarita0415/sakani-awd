
package tn.esprit.microservice1.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    private String telephone;
    private String universite;
    private String ville;
    private String role;

    // Preference de logement
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "housing_preference_id")
    private HousingPreference housingPreference;

    // Preference de mode de vie
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "lifestyle_preference_id")
    private LifestylePreference lifestylePreference;

    public Profile() {
    }

    public Profile(String nom, String prenom, String email,
                   String telephone, String universite,
                   String ville, String role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.universite = universite;
        this.ville = ville;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getUniversite() {
        return universite;
    }

    public void setUniversite(String universite) {
        this.universite = universite;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public HousingPreference getHousingPreference() {
        return housingPreference;
    }

    public void setHousingPreference(HousingPreference housingPreference) {
        this.housingPreference = housingPreference;
    }

    public LifestylePreference getLifestylePreference() {
        return lifestylePreference;
    }

    public void setLifestylePreference(LifestylePreference lifestylePreference) {
        this.lifestylePreference = lifestylePreference;
    }
}
