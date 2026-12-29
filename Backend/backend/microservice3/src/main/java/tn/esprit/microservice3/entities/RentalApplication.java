package tn.esprit.microservice3.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.microservice3.enums.ApplicationStatus;

import java.time.LocalDate;

/**
 * Candidature deposee par un etudiant pour un logement.
 * studentId -> reference vers MS1 (Profile), housingId -> reference vers MS2 (Housing).
 * Ces identifiants sont conserves sans relation directe avec les bases des autres MS.
 */
@Entity
@Table(name = "rental_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Verrou optimiste : deux decisions simultanees ne passent pas. */
    @Version
    @JsonIgnore
    private Long version;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long housingId;

    @Column(nullable = false)
    private LocalDate applicationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(columnDefinition = "TEXT")
    private String message;

    @PrePersist
    public void prePersist() {
        if (applicationDate == null) {
            applicationDate = LocalDate.now();
        }
        if (status == null) {
            status = ApplicationStatus.PENDING;
        }
    }
}
