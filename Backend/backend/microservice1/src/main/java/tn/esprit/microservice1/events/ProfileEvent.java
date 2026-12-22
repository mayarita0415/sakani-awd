package tn.esprit.microservice1.events;

public class ProfileEvent {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String role;

    public ProfileEvent() {
    }

    public ProfileEvent(Long id, String nom, String prenom,
                        String email, String role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}
