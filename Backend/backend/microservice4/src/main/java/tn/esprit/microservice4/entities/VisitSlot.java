
package tn.esprit.microservice4.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.microservice4.enums.SlotStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "visit_slots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long housingId;

    @Column(nullable = false)
    private String ownerId;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status;

    @OneToMany(
            mappedBy = "visitSlot",
            cascade = CascadeType.ALL
    )
    @JsonIgnore
    @Builder.Default
    private List<VisitBooking> bookings = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = SlotStatus.AVAILABLE;
        }
    }
}
