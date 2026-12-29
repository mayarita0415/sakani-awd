package tn.esprit.microservice1.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "lifestyle_preferences")
public class LifestylePreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ambiance;
    private String transport;
    private String habitudes;
    private String preferencesColocation;

    public LifestylePreference() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAmbiance() {
        return ambiance;
    }

    public void setAmbiance(String ambiance) {
        this.ambiance = ambiance;
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public String getHabitudes() {
        return habitudes;
    }

    public void setHabitudes(String habitudes) {
        this.habitudes = habitudes;
    }

    public String getPreferencesColocation() {
        return preferencesColocation;
    }

    public void setPreferencesColocation(String preferencesColocation) {
        this.preferencesColocation = preferencesColocation;
    }
}