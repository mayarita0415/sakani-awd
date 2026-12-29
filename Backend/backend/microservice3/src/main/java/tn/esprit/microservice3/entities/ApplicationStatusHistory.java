package tn.esprit.microservice3.entities;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.microservice3.enums.ApplicationStatus;

import java.time.LocalDateTime;

/**
 * Trace de chaque changement de statut d'une candidature.
 * oldStatus est null pour la creation initiale (-> PENDING).
 */
@Entity
@Table(name = "application_status_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus newStatus;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    @PrePersist
    public void prePersist() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }
}
