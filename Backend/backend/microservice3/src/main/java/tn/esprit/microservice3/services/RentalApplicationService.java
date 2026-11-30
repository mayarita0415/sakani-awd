package tn.esprit.microservice3.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice3.clients.HousingClient;
import tn.esprit.microservice3.clients.ProfileClient;
import tn.esprit.microservice3.dto.AnnonceDto;
import tn.esprit.microservice3.dto.ApplicationRequest;
import tn.esprit.microservice3.entities.ApplicationStatusHistory;
import tn.esprit.microservice3.entities.RentalApplication;
import tn.esprit.microservice3.enums.ApplicationStatus;
import tn.esprit.microservice3.events.ApplicationAcceptedEvent;
import tn.esprit.microservice3.events.ApplicationEventPublisher;
import tn.esprit.microservice3.repositories.ApplicationStatusHistoryRepository;
import tn.esprit.microservice3.repositories.RentalApplicationRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalApplicationService {

    /** Statuts pour lesquels une candidature est "active" (bloque un doublon). */
    private static final Set<ApplicationStatus> ACTIVE_STATUSES =
            EnumSet.of(ApplicationStatus.PENDING, ApplicationStatus.ACCEPTED);

    private final RentalApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final HousingClient housingClient;
    private final ProfileClient profileClient;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${sakani.clients.housing.enabled:true}")
    private boolean housingCheckEnabled;

    @Value("${sakani.clients.profile.enabled:false}")
    private boolean profileCheckEnabled;

    // SUBMIT
    @Transactional
    public RentalApplication submitApplication(ApplicationRequest request) {

        verifyStudentExists(request.getStudentId());
        verifyHousingAvailable(request.getHousingId());

        if (applicationRepository.existsByStudentIdAndHousingIdAndStatusIn(
                request.getStudentId(), request.getHousingId(), ACTIVE_STATUSES)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une candidature active existe deja pour ce logement"
            );
        }

        RentalApplication application = RentalApplication.builder()
                .studentId(request.getStudentId())
                .housingId(request.getHousingId())
                .message(request.getMessage())
                .applicationDate(LocalDate.now())
                .status(ApplicationStatus.PENDING)
                .build();

        application = applicationRepository.save(application);
        recordChange(application.getId(), null, ApplicationStatus.PENDING);

        return application;
    }

    // READ BY ID
    public RentalApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));
    }

    // READ BY STUDENT
    public List<RentalApplication> getApplicationsByStudent(Long studentId) {
        return applicationRepository.findByStudentId(studentId);
    }

    // READ BY HOUSING (candidatures recues par le proprietaire)
    public List<RentalApplication> getApplicationsByHousing(Long housingId) {
        return applicationRepository.findByHousingId(housingId);
    }

    // HISTORY
    public List<ApplicationStatusHistory> getHistory(Long applicationId) {
        getApplicationById(applicationId);
        return historyRepository.findByApplicationIdOrderByChangedAtAscIdAsc(applicationId);
    }

    // UPDATE STATUS (accepter / refuser / annuler)
    @Transactional
    public RentalApplication updateStatus(Long id, ApplicationStatus newStatus) {

        RentalApplication application = getApplicationById(id);

        if (newStatus == ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le statut PENDING ne peut pas etre defini manuellement"
            );
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seule une candidature en attente peut changer de statut"
            );
        }

        ApplicationStatus oldStatus = application.getStatus();
        application.setStatus(newStatus);
        application = applicationRepository.save(application);
        recordChange(application.getId(), oldStatus, newStatus);

        if (newStatus == ApplicationStatus.ACCEPTED) {
            eventPublisher.publishApplicationAccepted(new ApplicationAcceptedEvent(
                    application.getId(),
                    application.getStudentId(),
                    application.getHousingId(),
                    LocalDateTime.now()));
        }

        return application;
    }

    // CANCEL
    @Transactional
    public void cancelApplication(Long id) {

        RentalApplication application = getApplicationById(id);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une candidature deja traitee ne peut plus etre annulee"
            );
        }

        application.setStatus(ApplicationStatus.CANCELLED);
        applicationRepository.save(application);
        recordChange(application.getId(), ApplicationStatus.PENDING, ApplicationStatus.CANCELLED);
    }

    // ---------- helpers ----------

    private void recordChange(Long applicationId, ApplicationStatus oldStatus, ApplicationStatus newStatus) {
        historyRepository.save(ApplicationStatusHistory.builder()
                .applicationId(applicationId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedAt(LocalDateTime.now())
                .build());
    }

    /** Appel synchrone MS1 : le profil de l'etudiant doit exister. */
    private void verifyStudentExists(Long studentId) {
        if (!profileCheckEnabled) {
            return;
        }
        try {
            profileClient.getProfile(studentId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil etudiant introuvable");
        } catch (FeignException e) {
            log.error("MS1 (profile) indisponible", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service profil indisponible");
        }
    }

    /** Appel synchrone MS2 : le logement doit exister et etre disponible (annonce PUBLIEE). */
    private void verifyHousingAvailable(Long housingId) {
        if (!housingCheckEnabled) {
            return;
        }
        List<AnnonceDto> annonces;
        try {
            annonces = housingClient.getAnnoncesByLogement(housingId);
        } catch (FeignException e) {
            log.error("MS2 (annonce-service) indisponible", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service logement indisponible");
        }

        if (annonces == null || annonces.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Logement introuvable");
        }
        boolean available = annonces.stream().anyMatch(a -> "PUBLIEE".equals(a.getStatut()));
        if (!available) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Logement non disponible");
        }
    }
}
