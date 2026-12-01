
package tn.esprit.microservice4.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.microservice4.enums.VisitStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "visit_bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slot_id", nullable = false)
    private Long slotId;

    @Column(nullable = false)
    private String studentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "slot_id",
            referencedColumnName = "id",
            insertable = false,
            updatable = false
    )
    private VisitSlot visitSlot;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = VisitStatus.PENDING;
        }

        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
    }
}
