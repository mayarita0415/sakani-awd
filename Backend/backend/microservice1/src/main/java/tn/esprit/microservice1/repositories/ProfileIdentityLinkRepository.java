package tn.esprit.microservice1.repositories;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.microservice1.entities.ProfileIdentityLink;

public interface ProfileIdentityLinkRepository extends JpaRepository<ProfileIdentityLink, Long> {
    Optional<ProfileIdentityLink> findByIssuerAndSubject(String issuer, String subject);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from ProfileIdentityLink l join fetch l.profile where l.issuer = :issuer and l.subject = :subject")
    Optional<ProfileIdentityLink> findForUpdate(@Param("issuer") String issuer, @Param("subject") String subject);
}

