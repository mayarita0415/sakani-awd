package tn.esprit.microservice3.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

/** Message a publier, ecrit dans la meme transaction que le changement de statut. */
@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique : empeche d'enregistrer deux fois le meme evenement. */
    @Column(nullable = false, unique = true)
    private String eventKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime publishedAt;

    private int attempts;
}
