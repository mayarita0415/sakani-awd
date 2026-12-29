package tn.esprit.microservice1.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "profile_identity_links", uniqueConstraints = {
        @UniqueConstraint(name = "uk_profile_identity_subject", columnNames = {"issuer", "subject"}),
        @UniqueConstraint(name = "uk_profile_identity_profile", columnNames = "profile_id")
})
public class ProfileIdentityLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String issuer;

    @Column(nullable = false, length = 255)
    private String subject;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(nullable = false)
    private boolean creationEventPublished;

    protected ProfileIdentityLink() {}

    public ProfileIdentityLink(String issuer, String subject, Profile profile, boolean creationEventPublished) {
        this.issuer = issuer;
        this.subject = subject;
        this.profile = profile;
        this.creationEventPublished = creationEventPublished;
    }

    public Profile getProfile() { return profile; }
    public boolean isCreationEventPublished() { return creationEventPublished; }
    public void setCreationEventPublished(boolean published) { this.creationEventPublished = published; }
}
